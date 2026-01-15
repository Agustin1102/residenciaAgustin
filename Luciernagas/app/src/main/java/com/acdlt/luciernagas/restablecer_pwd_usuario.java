package com.acdlt.luciernagas;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class restablecer_pwd_usuario extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_restablecer_pwd_usuario);

        EditText etUsuario = findViewById(R.id.etUsuarioReset);
        EditText etNuevaPass = findViewById(R.id.etNuevaPass);
        EditText etConfirmarPass = findViewById(R.id.etConfirmarPass);
        Button btnReset = findViewById(R.id.btnResetPass);

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String usuario = etUsuario.getText().toString().trim();
                String nuevaPass = etNuevaPass.getText().toString().trim();
                String confirmarPass = etConfirmarPass.getText().toString().trim();

                if (usuario.isEmpty() || nuevaPass.isEmpty() || confirmarPass.isEmpty()) {
                    Toast.makeText(restablecer_pwd_usuario.this, getString(R.string.toastmake), Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!nuevaPass.equals(confirmarPass)) {
                    Toast.makeText(restablecer_pwd_usuario.this, getString(R.string.toastconfirm), Toast.LENGTH_SHORT).show();
                    return;
                }

                Modelo modelo = new Modelo();
                int res = modelo.actualizarContrasena(restablecer_pwd_usuario.this, usuario, nuevaPass);

                if (res == 1) {
                    Toast.makeText(restablecer_pwd_usuario.this, getString(R.string.toastpaswdactu), Toast.LENGTH_SHORT).show();
                    finish(); // Regresar a la pantalla anterior
                } else {
                    Toast.makeText(restablecer_pwd_usuario.this, getString(R.string.toastusrnoecontr), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_restablecer_pwd, menu);

        if (menu instanceof androidx.appcompat.view.menu.MenuBuilder) {
            androidx.appcompat.view.menu.MenuBuilder m = (androidx.appcompat.view.menu.MenuBuilder) menu;
            m.setOptionalIconsVisible(true);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_acerca_de) {
            Intent intent = new Intent(restablecer_pwd_usuario.this, AcercaDe.class);
            intent.putExtra("actividad_origen_acerca_de", "restablecer_pwd_usuario");
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_regresar) {
            Intent intent = new Intent(restablecer_pwd_usuario.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
