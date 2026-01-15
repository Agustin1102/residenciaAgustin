package com.acdlt.luciernagas;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AcercaDe extends AppCompatActivity {

    private String actividadOrigenacercade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Aquí enlazamos el layout que hicimos
        setContentView(R.layout.acerca_de);

        actividadOrigenacercade = getIntent().getStringExtra("actividad_origen_acerca_de");
    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_acerca_de, menu);

        if (menu instanceof androidx.appcompat.view.menu.MenuBuilder) {
            androidx.appcompat.view.menu.MenuBuilder m = (androidx.appcompat.view.menu.MenuBuilder) menu;
            m.setOptionalIconsVisible(true); // 👈 Forzamos que los íconos aparezcan
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_regresar) {
            if ("LoginActivity".equals(actividadOrigenacercade)){
                startActivity(new Intent(this, LoginActivity.class));
            } else if ("registro_Usuarios_activity".equals(actividadOrigenacercade)){
                startActivity(new Intent(this, registro_Usuarios_activity.class));
            }else if ("DashboardActivy".equals(actividadOrigenacercade)){
                startActivity(new Intent(this, DashboardActivity.class));
            }else if ("MainActivity".equals(actividadOrigenacercade)) {
                startActivity(new Intent(this, MainActivity.class));
            } else if ("configuracion_activity".equals(actividadOrigenacercade)){
                startActivity(new Intent(this, configuracion_activity.class));
            }else if ("ControlLed".equals(actividadOrigenacercade)){
                startActivity(new Intent(this, ControlLed.class));
            }else if ("VisionComputadora".equals(actividadOrigenacercade)){
                startActivity(new Intent(this, VisionComputadora.class));
            }else if ("Historial".equals(actividadOrigenacercade)){
                startActivity(new Intent(this, Historial.class));
            }else if ("restablecer_pwd_usuario".equals(actividadOrigenacercade)){
                startActivity(new Intent(this, restablecer_pwd_usuario.class));
            }
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}
