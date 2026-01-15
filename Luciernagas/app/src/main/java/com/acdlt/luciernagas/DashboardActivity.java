package com.acdlt.luciernagas;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.location.LocationManager;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DashboardActivity extends AppCompatActivity {

    private MaterialCardView cardCompuertas, cardOpcion2, cardOpcion3, cardOpcion4;
    private TextView tvBienvenida;
    private TextView statusTextViewco;

    private RelativeLayout mainLayout;
    private Handler handler = new Handler();
    private Random random = new Random();

    // Listas de luciérnagas
    private List<ImageView> fireflies = new ArrayList<>();
    private List<Runnable> fireflyAnimations = new ArrayList<>();

    // Drawables
    private Drawable fireflyOnDrawable;
    private Drawable fireflyOffDrawable;

    private int fireflySizePx;

    private final int intervalo = 2000;
    private Runnable runnable;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        mainLayout = findViewById(R.id.main_layout_dashboard);

        fireflyOnDrawable = getResources().getDrawable(R.drawable.luciernaga_on, null);
        fireflyOffDrawable = getResources().getDrawable(R.drawable.luciernaga_off, null);

        fireflySizePx = (int) (7 * getResources().getDisplayMetrics().density + 0.5f);

        for (int i = 0; i < 80; i++) createAndAnimateFirefly();

        String nombreUsuario = getIntent().getStringExtra("usuario");

        statusTextViewco = findViewById(R.id.statusTextViewco);
        tvBienvenida = findViewById(R.id.tvBienvenida);

        if (nombreUsuario != null && !nombreUsuario.isEmpty())
            tvBienvenida.setText(getString(R.string.tvBienvenida) + nombreUsuario);

        statusTextViewco.setText(getString(R.string.statusTV));

        cardCompuertas = findViewById(R.id.cardCompuertas);
        cardOpcion2 = findViewById(R.id.cardOpcion2);
        cardOpcion3 = findViewById(R.id.cardOpcion3);
        cardOpcion4 = findViewById(R.id.cardOpcion4);

        // Deshabilitar al inicio
        cardCompuertas.setEnabled(false);
        cardOpcion2.setEnabled(false);
        cardOpcion3.setEnabled(false);
        cardOpcion4.setEnabled(false);

        // Navegación
        cardCompuertas.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        cardOpcion2.setOnClickListener(v -> startActivity(new Intent(this, ControlLed.class)));
        cardOpcion3.setOnClickListener(v -> startActivity(new Intent(this, VisionComputadora.class)));
        cardOpcion4.setOnClickListener(v -> startActivity(new Intent(this, Historial.class)));

        // Tarea repetitiva
        runnable = () -> {
            verificarConexionWiFi();
            handler.postDelayed(runnable, intervalo);
        };
        handler.post(runnable);

        // Pedir permisos
        if (!hasPermissions()) {
            solicitarPermisos();
        } else {
            if (!isLocationEnabled()) pedirActivarGPS();
        }
    }

    // ---------------------------------------------------------------------------------------
    // PERMISOS
    // ---------------------------------------------------------------------------------------

    private boolean hasPermissions() {
        boolean location = checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        boolean notifications = true;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifications = checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }

        return location && notifications;
    }


    private void solicitarPermisos() {
        List<String> permisos = new ArrayList<>();
        permisos.add(android.Manifest.permission.ACCESS_FINE_LOCATION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisos.add(android.Manifest.permission.POST_NOTIFICATIONS);
        }

        requestPermissions(permisos.toArray(new String[0]), 2001);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 2001) {
            if (hasPermissions()) {
                if (!isLocationEnabled()) pedirActivarGPS();
            } else {
                Toast.makeText(this, "Debes conceder los permisos para continuar.", Toast.LENGTH_LONG).show();
                solicitarPermisos();

            }
        }
    }

    private boolean isLocationEnabled() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private void pedirActivarGPS() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Activar GPS");
        builder.setMessage("Debes activar la ubicación (GPS) para detectar la red del ESP32.");
        builder.setCancelable(false);
        builder.setPositiveButton("Activar", (dialog, which) -> {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivity(intent);
        });
        builder.show();
    }

    // ---------------------------------------------------------------------------------------
    // CONEXIÓN A ESP32
    // ---------------------------------------------------------------------------------------

    private boolean estaConectadoRedESP32() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        if (wifiManager != null) {
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();

            if (wifiInfo != null) {
                String ssid = wifiInfo.getSSID();
                return ssid != null && ssid.equals("\"FireflyBox\"");
            }
        }
        return false;
    }

    private void verificarConexionWiFi() {
        runOnUiThread(() -> {
            if (estaConectadoRedESP32()) {

                statusTextViewco.setText(getString(R.string.verificarConexionyes));

                cardCompuertas.setEnabled(true);
                cardOpcion2.setEnabled(true);
                cardOpcion3.setEnabled(true);
                cardOpcion4.setEnabled(true);

                cardCompuertas.setAlpha(1f);
                cardOpcion2.setAlpha(1f);
                cardOpcion3.setAlpha(1f);
                cardOpcion4.setAlpha(1f);

            } else {

                statusTextViewco.setText(getString(R.string.verificarConexionno));

                cardCompuertas.setEnabled(false);
                cardOpcion2.setEnabled(false);
                cardOpcion3.setEnabled(false);
                cardOpcion4.setEnabled(false);

                cardCompuertas.setAlpha(0.5f);
                cardOpcion2.setAlpha(0.5f);
                cardOpcion3.setAlpha(0.5f);
                cardOpcion4.setAlpha(0.5f);
            }
        });
    }

    // ---------------------------------------------------------------------------------------
    // ANIMACIÓN DE LUCIÉRNAGAS
    // ---------------------------------------------------------------------------------------

    private void createAndAnimateFirefly() {
        final ImageView firefly = new ImageView(this);
        firefly.setImageDrawable(fireflyOffDrawable);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(fireflySizePx, fireflySizePx);

        int w = getResources().getDisplayMetrics().widthPixels;
        int h = getResources().getDisplayMetrics().heightPixels;

        params.leftMargin = random.nextInt(w - fireflySizePx);
        params.topMargin = random.nextInt(h - fireflySizePx);

        firefly.setLayoutParams(params);
        mainLayout.addView(firefly);

        fireflies.add(firefly);

        Runnable fireflyAnimation = new Runnable() {
            private boolean isOn = false;

            @Override
            public void run() {
                isOn = !isOn;
                firefly.setImageDrawable(isOn ? fireflyOnDrawable : fireflyOffDrawable);

                handler.postDelayed(this, random.nextInt(1000) + 500);
            }
        };

        fireflyAnimations.add(fireflyAnimation);
        handler.postDelayed(fireflyAnimation, random.nextInt(1000));
    }

    // ---------------------------------------------------------------------------------------
    // MENÚ
    // ---------------------------------------------------------------------------------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_configuracion) {
            startActivity(new Intent(this, configuracion_activity.class));
            return true;
        }

        else if (id == R.id.menu_cerrar_sesion) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }

        else if (id == R.id.menu_acerca_de) {
            startActivity(new Intent(this, AcercaDe.class));
            return true;
        }

        else if (id == R.id.menu_regresar) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        for (Runnable r : fireflyAnimations) handler.removeCallbacks(r);
    }
}
