package com.acdlt.luciernagas;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class configuracion_activity extends AppCompatActivity {
        private TextView tvEstadoConexion;
        private Button btnConfigurarWifi;

        private String actividadOrigen;

        // Dirección IP del ESP32 a la que se debe conectar
        private final String ESP32_SSID = "FireflyBox"; // Reemplaza con el nombre de tu red Wi-Fi del ESP32

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_configuracion);

            actividadOrigen = getIntent().getStringExtra("actividad_origen");

            tvEstadoConexion = findViewById(R.id.tvEstadoConexion);
            btnConfigurarWifi = findViewById(R.id.btnConfigurarWifi);

            btnConfigurarWifi.setOnClickListener(v -> {
                // Abre la configuración de Wi-Fi del sistema para que el usuario se conecte
                Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
                startActivity(intent);
            });
        }

        @Override
        protected void onResume() {
            super.onResume();
            // Checa el estado de la conexión cada vez que la actividad vuelve al primer plano
            checkWifiConnection();
        }

        private void checkWifiConnection() {
            ConnectivityManager connManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo wifiInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);

            if (wifiInfo != null && wifiInfo.isConnected()) {
                WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                WifiInfo connectionInfo = wifiManager.getConnectionInfo();
                String ssid = connectionInfo.getSSID().replace("\"", ""); // Eliminar comillas

                if (ssid.equals(ESP32_SSID)) {
                    tvEstadoConexion.setText(getString(R.string.tvEstado) + ssid);
                    tvEstadoConexion.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    Toast.makeText(this, getString(R.string.toastmakewifi), Toast.LENGTH_SHORT).show();
                } else {
                    tvEstadoConexion.setText(getString(R.string.tvEstadodesco));
                    tvEstadoConexion.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    Toast.makeText(this, getString(R.string.toastmakewifiotrared) + ssid, Toast.LENGTH_LONG).show();
                }
            } else {
                tvEstadoConexion.setText(getString(R.string.tvEstadodesco));
                tvEstadoConexion.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                Toast.makeText(this, getString(R.string.toastwifi), Toast.LENGTH_SHORT).show();
            }
        }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_configuracion, menu);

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
            Intent intent = new Intent(configuracion_activity.this, AcercaDe.class);
            intent.putExtra("actividad_origen_acerca_de", "configuracion_activity");
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_regresar) {
            if ("DashboardActivy".equals(actividadOrigen)){
                startActivity(new Intent(this, DashboardActivity.class));
            } else if ("MainActivity".equals(actividadOrigen)) {
                startActivity(new Intent(this, MainActivity.class));
            }
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    }