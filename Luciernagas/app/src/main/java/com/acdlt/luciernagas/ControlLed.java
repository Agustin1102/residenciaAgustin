package com.acdlt.luciernagas;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class ControlLed extends AppCompatActivity {

    private Esp32Client esp32Client; // Instancia de la clase Esp32Client

    private MaterialCardView btnLedsOn, btnLedsOff, btnHembras, btnMachos, btnUnaHembra, btnTresMachos, btnUnLed;

    private final Handler handler = new Handler();
    private final int intervalo = 2000; // 2 segundos
    private Runnable runnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.controlled);

        // Inicializar el cliente con la IP de tu ESP32
        String esp32IP = "192.168.4.1";
        esp32Client = new Esp32Client(esp32IP);

        // Inicialización de los botones existentes y nuevos
        btnLedsOn = findViewById(R.id.cardLedOn);
        btnLedsOff = findViewById(R.id.cardLedOff);
        btnHembras = findViewById(R.id.cardHembras);
        btnMachos = findViewById(R.id.cardMachos);
        btnUnaHembra = findViewById(R.id.cardUnaHembra);
        btnTresMachos = findViewById(R.id.cardTresMachos);
        btnUnLed = findViewById(R.id.cardUnLed);

        // Inicialmente deshabilitados hasta que haya conexión
        habilitarBotones(false);

        // Configurar los Click Listeners usando el nuevo cliente
        btnLedsOn.setOnClickListener(v -> esp32Client.sendCommand(this, "/encenderLeds"));
        btnLedsOff.setOnClickListener(v -> esp32Client.sendCommand(this, "/apagarLeds"));
        btnHembras.setOnClickListener(v -> esp32Client.sendCommand(this, "/hembras"));
        btnMachos.setOnClickListener(v -> esp32Client.sendCommand(this, "/machos"));
        btnUnaHembra.setOnClickListener(v -> esp32Client.sendCommand(this, "/una_hembra"));
        btnTresMachos.setOnClickListener(v -> esp32Client.sendCommand(this, "/tres_machos"));
        btnUnLed.setOnClickListener(v -> esp32Client.sendCommand(this, "/un_led"));

        // ---------------- CONSULTA PERIÓDICA ----------------
        runnable = new Runnable() {
            @Override
            public void run() {
                //verificarConexionEsp32();
                verificarConexionWiFi();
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
                habilitarBotones(true);
            } else {
                habilitarBotones(false);
            }
        });
    }

    private void habilitarBotones(boolean habilitar) {
        setEstadoCard(btnLedsOn, habilitar);
        setEstadoCard(btnLedsOff, habilitar);
        setEstadoCard(btnHembras, habilitar);
        setEstadoCard(btnMachos, habilitar);
        setEstadoCard(btnUnaHembra, habilitar);
        setEstadoCard(btnTresMachos, habilitar);
        setEstadoCard(btnUnLed, habilitar);
    }


    private void setEstadoCard(MaterialCardView card, boolean habilitar) {
        card.setEnabled(habilitar);
        card.setAlpha(habilitar ? 1.0f : 0.5f); // Se ve apagada si está deshabilitada
    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_control_led, menu);
        if (menu instanceof androidx.appcompat.view.menu.MenuBuilder) {
            ((androidx.appcompat.view.menu.MenuBuilder) menu).setOptionalIconsVisible(true);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_acerca_de) {
            Toast.makeText(this, getString(R.string.menuacercade), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ControlLed.this, AcercaDe.class);
            intent.putExtra("actividad_origen_acerca_de", "ControlLed");
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_regresar) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cierra el cliente ESP32 para liberar el executor
        if (esp32Client != null) {
            esp32Client.close();
        }
    }
}