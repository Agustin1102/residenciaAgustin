package com.acdlt.luciernagas;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import android.location.Address;
import android.location.Geocoder;
import java.util.Locale;
import java.util.List;
import android.util.Log;


public class VisionComputadora extends AppCompatActivity {

    private ImageView cameraImage;
    private Handler handler = new Handler();
    private Runnable refresher;

    private String cameraUrl = "http://192.168.4.100/cam-hi.jpg";
    private String esp32Url = "http://192.168.4.1/cerrar"; // endpoint para cerrar compuertas
    private String esp32AbrirUrl = "http://192.168.4.1/abrir"; // endpoint para abrir compuertas
    private int refreshRate = 300; // ms entre capturas

    private Bitmap lastFrame = null;
    private static final String CHANNEL_ID = "alerta_movimiento";

    private FusedLocationProviderClient fusedLocationClient;
    private static final int PERMISSION_REQUEST_CODE = 1001;

    // 🆕 VARIABLE DE ESTADO: True si ya se detectó movimiento, se cerró la compuerta
    // y se suprimieron las alertas hasta la reapertura manual.
    private boolean isDoorClosedAndAlarmed = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.visioncomputadora);

        cameraImage = findViewById(R.id.cameraImage);
        Button btnAbrir = findViewById(R.id.btnAbrirCompuerta);

        createNotificationChannel();

        refresher = new Runnable() {
            @Override
            public void run() {
                new Thread(() -> {
                    try {
                        String urlWithTime = cameraUrl + "?t=" + System.currentTimeMillis();
                        InputStream in = new URL(urlWithTime).openStream();
                        Bitmap bitmap = BitmapFactory.decodeStream(in);

                        if (bitmap != null) {
                            runOnUiThread(() -> cameraImage.setImageBitmap(bitmap));

                            boolean motionDetected = detectMotion(bitmap);
                            boolean fireflyDetected = detectFirefly(bitmap);

                            // 🚨 LÓGICA DE ALERTA: Solo si NO está bloqueada por cierre previo
                            if (!isDoorClosedAndAlarmed && (motionDetected || fireflyDetected)) {

                                notifyEsp32(); // Cierra la compuerta
                                sendNotification(motionDetected, fireflyDetected); // Envía la notificación

                                // ✅ Registrar ubicación en historial
                                checkLocationPermissionAndRegister();

                                // 🛑 BLOQUEAR: Pone el sistema en estado de supresión de alertas
                                isDoorClosedAndAlarmed = true;
                                Log.i("VisionComputadora", "Movimiento detectado y compuerta cerrada. Alerta bloqueada.");
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                handler.postDelayed(this, refreshRate);
            }
        };

        handler.post(refresher);

        btnAbrir.setOnClickListener(v -> {
            new Thread(() -> {
                try {
                    // Envía la solicitud de abrir al ESP32
                    URL url = new URL(esp32AbrirUrl);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.getInputStream().close();
                    conn.disconnect();

                    // 🔓 DESBLOQUEAR: Reinicia el estado para permitir futuras alertas
                    isDoorClosedAndAlarmed = false;
                    Log.i("VisionComputadora", "Compuerta abierta manualmente. Alerta desbloqueada.");

                    runOnUiThread(() -> Toast.makeText(this, "Compuerta abierta. Sistema reactivado.", Toast.LENGTH_SHORT).show());

                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this, "Error al intentar abrir compuerta.", Toast.LENGTH_SHORT).show());
                    e.printStackTrace();
                }
            }).start();
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

    }

    // 🔍 Detectar movimiento comparando frames
    private boolean detectMotion(Bitmap currentFrame) {
        if (lastFrame == null) {
            lastFrame = currentFrame;
            return false;
        }

        Bitmap small1 = Bitmap.createScaledBitmap(lastFrame, 32, 24, true);
        Bitmap small2 = Bitmap.createScaledBitmap(currentFrame, 32, 24, true);

        long diff = 0;
        for (int y = 0; y < small1.getHeight(); y++) {
            for (int x = 0; x < small1.getWidth(); x++) {
                int p1 = small1.getPixel(x, y);
                int p2 = small2.getPixel(x, y);
                diff += Math.abs(((p1 & 0xFF) - (p2 & 0xFF)));
            }
        }

        lastFrame = currentFrame;
        return diff > 10000; // umbral de sensibilidad
    }

    // ✨ Detectar "luciérnagas" (píxeles brillantes)
    private boolean detectFirefly(Bitmap frame) {
        Bitmap small = Bitmap.createScaledBitmap(frame, 64, 48, true);
        int brightCount = 0;

        for (int y = 0; y < small.getHeight(); y++) {
            for (int x = 0; x < small.getWidth(); x++) {
                int pixel = small.getPixel(x, y);
                int r = (pixel >> 16) & 0xFF;
                int g = (pixel >> 8) & 0xFF;
                int b = pixel & 0xFF;

                // Si es muy brillante y tiene tono amarillento
                if (r > 220 && g > 200 && b < 180) {
                    brightCount++;
                }
            }
        }

        // si hay más de 10 píxeles muy brillantes, se considera luciérnaga
        return brightCount > 10;
    }

    private void notifyEsp32() {
        new Thread(() -> {
            try {
                // Usa la URL para cerrar
                HttpURLConnection conn = (HttpURLConnection) new URL(esp32Url).openConnection();
                conn.setRequestMethod("GET");
                conn.getInputStream().close();
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void sendNotification(boolean motion, boolean firefly) {
        String title = motion
                ? getString(R.string.notification_motion_title)
                : getString(R.string.notification_firefly_title);

        String text = motion
                ? getString(R.string.notification_motion_text)
                : getString(R.string.notification_firefly_text);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(new long[]{0, 400, 200, 400});

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                        android.content.pm.PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.channel_name);
            String description = getString(R.string.channel_description);
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void checkLocationPermissionAndRegister() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISSION_REQUEST_CODE);
        } else {
            getLocationAndRegisterHistory();
        }
    }

    @SuppressLint("MissingPermission")
    private void getLocationAndRegisterHistory() {
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        registrarUbicacion(location.getLatitude(), location.getLongitude());
                    } else {
                        registrarHistorialAsync(getString(R.string.location_not_available));
                    }
                })
                .addOnFailureListener(this, e ->
                        registrarHistorialAsync(getString(R.string.error_getting_location)));
    }

    private void registrarUbicacion(double lat, double lon) {
        new Thread(() -> {
            String ubicacion;
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);

                if (addresses != null && !addresses.isEmpty()) {
                    ubicacion = addresses.get(0).getAddressLine(0);
                } else {
                    ubicacion = "Lat: " + lat + ", Lon: " + lon;
                }
            } catch (Exception e) {
                Log.e("VisionComputadora", getString(R.string.error_geocoding_location), e);
                ubicacion = "Lat: " + lat + ", Lon: " + lon;
            }

            ModeloHistorial modeloHistorial = new ModeloHistorial();
            modeloHistorial.insertaHistorial(this, ubicacion, resultado -> runOnUiThread(() ->
                    Toast.makeText(this,
                            resultado == 1
                                    ? getString(R.string.history_recorded)
                                    : getString(R.string.error_recording_history),
                            Toast.LENGTH_SHORT).show()
            ));
        }).start();
    }

    private void registrarHistorialAsync(String ubicacion) {
        ModeloHistorial modeloHistorial = new ModeloHistorial();
        modeloHistorial.insertaHistorial(this, ubicacion, resultado -> runOnUiThread(() ->
                Toast.makeText(this,
                        resultado == 1
                                ? getString(R.string.history_recorded)
                                : getString(R.string.error_recording_history),
                        Toast.LENGTH_SHORT).show()
        ));
    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vision_computadora, menu);

        if (menu instanceof androidx.appcompat.view.menu.MenuBuilder) {
            androidx.appcompat.view.menu.MenuBuilder m = (androidx.appcompat.view.menu.MenuBuilder) menu;
            m.setOptionalIconsVisible(true); // 👈 Forzamos que los íconos aparezcan
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_acerca_de) {
            Toast.makeText(this,getString(R.string.menuacercade), Toast.LENGTH_SHORT). show();
            Intent intent = new Intent(VisionComputadora.this, AcercaDe.class);
            intent.putExtra("actividad_origen_acerca_de", "MainActivity");
            startActivity(intent);
            return true;
        }else if (id == R.id.menu_regresar) {
            Intent intent = new Intent(VisionComputadora.this, DashboardActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }



    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(refresher);
    }
}