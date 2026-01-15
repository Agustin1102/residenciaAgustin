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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class registro_Usuarios_activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_usuarios);

        Button btnInserta = findViewById(R.id.btnRegistra);

        btnInserta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Modelo obj = new Modelo();
                UsuariosC usr = new UsuariosC();

                EditText cve = findViewById(R.id.etUsuario);
                EditText psw = findViewById(R.id.etContrasena);
                EditText pswConfirm = findViewById(R.id.etContrasenaConfirm);

                String usuario = cve.getText().toString().trim();
                String contrasena = psw.getText().toString().trim();
                String confirmar = pswConfirm.getText().toString().trim();

                // Validación campos vacíos
                if (usuario.isEmpty() || contrasena.isEmpty() || confirmar.isEmpty()) {
                    Toast.makeText(registro_Usuarios_activity.this, getString(R.string.toastmake), Toast.LENGTH_SHORT).show();
                    return;
                }

                // Validación contraseñas iguales
                if (!contrasena.equals(confirmar)) {
                    Toast.makeText(registro_Usuarios_activity.this, getString(R.string.toastconfirm), Toast.LENGTH_SHORT).show();
                    return;
                }

                usr.setId(cve.getText().toString());
                usr.setContrasenia(psw.getText().toString());
                int resInsert = obj.insertaUsuario(registro_Usuarios_activity.this, usr);
                if( resInsert==1){
                    Toast.makeText(registro_Usuarios_activity.this, getString(R.string.texttoas),Toast.LENGTH_SHORT).show();
                    cve.setText("");
                    psw.setText("");
                    pswConfirm.setText("");
                }else {
                    Toast.makeText(registro_Usuarios_activity.this, getString(R.string.toastmake),Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_registro, menu);

        if (menu instanceof androidx.appcompat.view.menu.MenuBuilder) {
            androidx.appcompat.view.menu.MenuBuilder m = (androidx.appcompat.view.menu.MenuBuilder) menu;
            m.setOptionalIconsVisible(true);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_olvido) {
            Toast.makeText(this, getString(R.string.toastmenuolvido), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(registro_Usuarios_activity.this, restablecer_pwd_usuario.class);
            startActivity(intent);
            return true;
        }else if (id == R.id.menu_acerca_de) {
            Intent intent = new Intent(registro_Usuarios_activity.this, AcercaDe.class);
            intent.putExtra("actividad_origen_acerca_de", "registro_Usuarios_activity");
            startActivity(intent);
            return true;
        }else if (id == R.id.menu_regresar) {
            Intent intent = new Intent(registro_Usuarios_activity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}