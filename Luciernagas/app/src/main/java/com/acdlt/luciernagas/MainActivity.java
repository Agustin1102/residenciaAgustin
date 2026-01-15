package com.acdlt.luciernagas;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.location.Address;
import android.location.Geocoder;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Notification;

import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private CardView openButton, openButton1, openButton2, closeButton;
    private CardView autoButton, manualButton;
    private TextView statusTextView, alertTextView;
    private TextView autoButtonText;

    private Esp32Client esp32Client;
    private ModeloHistorial modeloHistorial;
    private FusedLocationProviderClient fusedLocationClient;

    private static final int PERMISSION_REQUEST_CODE = 1001;
    private static final String CHANNEL_ID = "alerta_esp32";

    private final Handler handler = new Handler();
    private final int intervalo = 2000; // 2 segundos
    private Runnable runnable;

    private boolean modoAutomatico = false;
    private boolean conectado = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        openButton = findViewById(R.id.openButton);
        openButton1 = findViewById(R.id.openButton1);
        openButton2 = findViewById(R.id.openButton2);
        closeButton = findViewById(R.id.closeButton);

        autoButton = findViewById(R.id.autoButton);


        autoButtonText = findViewById(R.id.autoButtonText);


        statusTextView = findViewById(R.id.statusTextView);
        alertTextView = findViewById(R.id.alertTextView);



        String esp32Ip = "192.168.4.1";
        esp32Client = new Esp32Client(esp32Ip);

        modeloHistorial = new ModeloHistorial();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        crearCanalNotificacion();

        statusTextView.setText(getString(R.string.statusTV));

        // ---------------- BOTONES ----------------
        openButton.setOnClickListener(v -> {
            esp32Client.sendCommand(this, "/abrir");
            checkLocationPermission();
        });

        openButton1.setOnClickListener(v -> {
            esp32Client.sendCommand(this, "/abrir1");
            checkLocationPermission();
        });

        openButton2.setOnClickListener(v -> {
            esp32Client.sendCommand(this, "/abrir2");
            checkLocationPermission();
        });

        closeButton.setOnClickListener(v ->
                esp32Client.sendCommand(this, "/cerrar")
        );

        autoButton.setOnClickListener(v -> {
            modoAutomatico = !modoAutomatico;
            autoButtonText.setText(modoAutomatico ? getString(R.string.autobtnTextOn) : getString(R.string.autobtnTextOFF));
            // Cambiar color del botón
            int colorOn = ContextCompat.getColor(this, R.color.verde_activo);
            int colorOff = ContextCompat.getColor(this, R.color.gris_inactivo);
            autoButton.setBackgroundTintList(ColorStateList.valueOf(modoAutomatico ? colorOn : colorOff));


            Toast.makeText(this, getString(R.string.toastAutobtn) +
                    (modoAutomatico ? getString(R.string.toastAutomodoac) : getString(R.string.toastAutomododesc)),
                    Toast.LENGTH_SHORT).show();
            esp32Client.sendCommand(this, modoAutomatico ? "/modo_automatico" : "/modo_manual");
            mostrarNotificacion(getString(R.string.notificacionTitulo),
                    modoAutomatico ? getString(R.string.notificacionauto) : getString(R.string.notificacionautodes));

            habilitarBotonesPuertas(!modoAutomatico);

            checkLocationPermission();
        });


        // ---------------- CONSULTA PERIÓDICA ----------------
        runnable = new Runnable() {
            @Override
            public void run() {
                //verificarConexionEsp32();
                verificarConexionWiFi();
                verificarAlertaEsp32(); // Siempre verificar alertas
                handler.postDelayed(this, intervalo);
            }
        };
        handler.post(runnable);
    }

    private boolean estaConectadoRedESP32(){
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null) {
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            if (wifiInfo != null) {
                String ssid = wifiInfo.getSSID();
                // Asegúrate de incluir las comillas del SSID
                return ssid != null && ssid.equals("\"FireflyBox\"");
            }
        }
        return false;
    }

    private void verificarConexionWiFi() {
        runOnUiThread(() -> {
            if (estaConectadoRedESP32()) {
                statusTextView.setText(getString(R.string.verificarConexionyes));

                if (modoAutomatico) {
                    // 👇 Si está en automático, mantener bloqueados los de puertas
                    habilitarBotonesPuertas(false);
                    setEstadoCard(autoButton, true);    // Auto siempre habilitado
                } else {
                    habilitarBotones(true);
                }

            } else {
                statusTextView.setText(getString(R.string.verificarConexionno));
                habilitarBotones(false);
            }
        });
    }

    private void habilitarBotonesPuertas(boolean habilitar) {
        setEstadoCard(openButton, habilitar);
        setEstadoCard(openButton1, habilitar);
        setEstadoCard(openButton2, habilitar);
        setEstadoCard(closeButton, habilitar);
    }


    private void habilitarBotones(boolean habilitar) {
        setEstadoCard(openButton, habilitar);
        setEstadoCard(openButton1, habilitar);
        setEstadoCard(openButton2, habilitar);
        setEstadoCard(closeButton, habilitar);
        setEstadoCard(autoButton, habilitar);
    }

    private void setEstadoCard(CardView card, boolean habilitar) {
        card.setEnabled(habilitar);
        card.setAlpha(habilitar ? 1.0f : 0.5f); // 100% visible si está habilitada, 50% si está deshabilitada
    }

    private void enviarComandoSeguro(String comando){
        if (estaConectadoRedESP32()){
            esp32Client.sendCommand(this, comando);
            checkLocationPermission();
        } else {
            Toast.makeText(this, getString(R.string.toastcomand), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(runnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable);
    }

    // ------------------ UBICACIÓN ------------------
    private void checkLocationPermission() {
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
                        registrarHistorialAsync(getString(R.string.registrarUbicacionerror));
                    }
                })
                .addOnFailureListener(this, e -> registrarHistorialAsync(getString(R.string.errorUbicacionregis)));
    }

    private void registrarUbicacion(double lat, double lon) {
        new Thread(() -> {
            String ubicacion;
            try {
                Geocoder geocoder = new Geocoder(MainActivity.this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);

                if (addresses != null && !addresses.isEmpty()) {
                    ubicacion = addresses.get(0).getAddressLine(0);
                } else {
                    ubicacion = "Lat: " + lat + ", Lon: " + lon;
                }
            } catch (IOException e) {
                Log.e("MainActivity", getString(R.string.msgLocalizacion), e);
                ubicacion = "Lat: " + lat + ", Lon: " + lon;
            }

            modeloHistorial.insertaHistorial(MainActivity.this, ubicacion, resultado -> runOnUiThread(() -> {
                Toast.makeText(MainActivity.this,
                        resultado == 1 ? "Historial registrado" : "Error al registrar historial",
                        Toast.LENGTH_SHORT).show();
            }));
        }).start();
    }

    private void registrarHistorialAsync(String ubicacion) {
        modeloHistorial.insertaHistorial(this, ubicacion, resultado -> runOnUiThread(() -> {
            Toast.makeText(MainActivity.this,
                    resultado == 1 ? "Historial registrado" : "Error al registrar historial",
                    Toast.LENGTH_SHORT).show();
        }));
    }

    // ------------------ NOTIFICACIONES ------------------
    private void crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence nombre = "Alertas ESP32";
            String descripcion = "Notificaciones automáticas de ESP32";
            int importancia = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel canal = new NotificationChannel(CHANNEL_ID, nombre, importancia);
            canal.setDescription(descripcion);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(canal);
        }
    }

    private void mostrarNotificacion(String titulo, String mensaje) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.luciernaga)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setDefaults(Notification.DEFAULT_ALL);

        int notificationId = (int) System.currentTimeMillis();
        NotificationManagerCompat.from(this).notify(notificationId, builder.build());
    }

    // ------------------ CONSULTA ESP32 ------------------
    private void verificarAlertaEsp32() {
        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.4.1/alerta");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(2000);
                connection.setReadTimeout(2000);

                if (connection.getResponseCode() == 200) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) response.append(inputLine);
                    in.close();

                    String alerta = response.toString();

                    runOnUiThread(() -> {
                        if (alerta.contains("Movimiento detectado")) {
                            mostrarNotificacion(getString(R.string.notificacion_movimiento),
                                    getString(R.string.alert_movimiento_detectado));
                            alertTextView.setText(getString(R.string.tv_movimiento_detectado));
                        } else if (alerta.contains("Compuerta abierta")) {
                            mostrarNotificacion(getString(R.string.notificacion_compuerta_abierta),
                                    getString(R.string.alert_compuerta_abierta));
                            alertTextView.setText(getString(R.string.tv_compuerta_abierta));
                        } else if (alerta.contains("Compuerta cerrada")) {
                            mostrarNotificacion(getString(R.string.notificacion_compuerta_cerrada),
                                    getString(R.string.alert_compuerta_cerrada));
                            alertTextView.setText(getString(R.string.tv_compuerta_cerrada));
                        } else if (alerta.contains("Modo automático activado")) {
                            mostrarNotificacion(getString(R.string.notificacion_modo_automatico),
                                    "Modo automático activado");
                            autoButtonText.setText(getString(R.string.modo_automatico_on));
                            modoAutomatico = true;
                        } else if (alerta.contains("Modo automático desactivado")) {
                            mostrarNotificacion(getString(R.string.notificacion_modo_automatico),
                                    "Modo automático desactivado");

                            autoButtonText.setText(getString(R.string.modo_automatico_off));
                            modoAutomatico = false;
                        }

                        // 👇 Refrescar botones después de cada alerta según el estado actual
                        if (modoAutomatico) {
                            habilitarBotonesPuertas(false);
                        } else {
                            habilitarBotones(true);
                        }
                    });

                }
                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (esp32Client != null) esp32Client.close();
        handler.removeCallbacks(runnable);
    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_control_compuertas, menu);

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
            Intent intent = new Intent(MainActivity.this, AcercaDe.class);
            intent.putExtra("actividad_origen_acerca_de", "MainActivity");
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_configuracion) {
            Toast.makeText(this, getString(R.string.menuConfig), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, configuracion_activity.class);
            intent.putExtra("actividad_origen", "DashboardActivity");
            startActivity(intent);
            return true;
        }else if (id == R.id.menu_regresar) {
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
