package com.acdlt.luciernagas;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsuario, etContrasena;
    private Button btnLogin;
    private CheckBox cbRecordar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        etUsuario = findViewById(R.id.etUsuario);
        etContrasena = findViewById(R.id.etContrasena);
        btnLogin = findViewById(R.id.btnLogin);
        cbRecordar = findViewById(R.id.cbRecordar);

        // 🔹 SharedPreferences para guardar login
        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);

        // Si ya guardó antes, rellenamos los campos
        etUsuario.setText(prefs.getString("usuario", ""));
        etContrasena.setText(prefs.getString("password", ""));
        cbRecordar.setChecked(prefs.getBoolean("recordar", false));

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String usuario = etUsuario.getText().toString().trim();
                String contrasena = etContrasena.getText().toString().trim();

                if (usuario.isEmpty() || contrasena.isEmpty()) {
                    Toast.makeText(LoginActivity.this, getString(R.string.toastdatos), Toast.LENGTH_SHORT).show();
                    return;
                }

                // 🔹 Validamos usuario contra la BD
                Modelo modelo = new Modelo();
                if (modelo.validarUsuario(LoginActivity.this, usuario, contrasena)) {

                    // Guardar solo si el CheckBox está marcado
                    if (cbRecordar.isChecked()) {
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString("usuario", usuario);
                        editor.putString("password", contrasena);
                        editor.putBoolean("recordar", true);
                        editor.apply();
                    } else {
                        prefs.edit().clear().apply(); // Limpia si no quiere recordar
                    }

                    // Ir al Dashboard
                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    intent.putExtra("usuario", usuario);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, getString(R.string.toastIncorrecto), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_login, menu);

        if (menu instanceof androidx.appcompat.view.menu.MenuBuilder) {
            androidx.appcompat.view.menu.MenuBuilder m = (androidx.appcompat.view.menu.MenuBuilder) menu;
            m.setOptionalIconsVisible(true);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_registrar) {
            Intent intent = new Intent(LoginActivity.this, registro_Usuarios_activity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_olvido) {
            Toast.makeText(this, getString(R.string.toastmenuolvido), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, restablecer_pwd_usuario.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_acerca_de) {
            Intent intent = new Intent(LoginActivity.this, AcercaDe.class);
            intent.putExtra("actividad_origen_acerca_de", "LoginActivity");
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
