package com.acdlt.luciernagas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class Modelo {

    // Obtiene la conexión
    public SQLiteDatabase getConn(Context context) {
        ConexionSQLite conn = new ConexionSQLite(context);
        return conn.getWritableDatabase();
    }

    // Inserta un usuario en la BD
    public int insertaUsuario(Context context, UsuariosC c) {
        int res = 0;
        SQLiteDatabase db = null;

        try {
            db = this.getConn(context);

            ContentValues values = new ContentValues();
            values.put("id", c.getId());
            values.put("contrasenia", c.getContrasenia());

            long result = db.insert("usuarios", null, values);

            if (result != -1) {
                res = 1; // OK
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
        return res;
    }

    // 🔹 Valida usuario y contraseña
    public boolean validarUsuario(Context context, String id, String contrasenia) {
        boolean valido = false;
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getConn(context);

            cursor = db.rawQuery(
                    "SELECT * FROM usuarios WHERE id=? AND contrasenia=?",
                    new String[]{id, contrasenia}
            );

            if (cursor.moveToFirst()) {
                valido = true; // Sí existe el usuario con esa contraseña
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }

        return valido;
    }

    // 🔹 Actualiza la contraseña de un usuario existente
    public int actualizarContrasena(Context context, String id, String nuevaContrasenia) {
        int res = 0;
        SQLiteDatabase db = null;

        try {
            db = this.getConn(context);

            ContentValues values = new ContentValues();
            values.put("contrasenia", nuevaContrasenia);

            // update devuelve cuántas filas fueron modificadas
            int filas = db.update("usuarios", values, "id=?", new String[]{id});

            if (filas > 0) {
                res = 1; // OK
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }

        return res;
    }

}
