package com.acdlt.luciernagas;

import static com.itextpdf.text.factories.GreekAlphabetFactory.getString;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ModeloHistorial {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Obtiene la conexión
    private SQLiteDatabase getConn(Context context) {
        ConexionSQLite conn = new ConexionSQLite(context);
        return conn.getWritableDatabase();
    }

    // Inserta registro automático con fecha, hora y ubicación en segundo plano
    public void insertaHistorial(Context context, String ubicacion, HistorialCallback callback) {
        executor.execute(() -> {
            int res = 0;
            SQLiteDatabase db = null;

            try {
                db = getConn(context);

                String fecha = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                String hora = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());

                ContentValues values = new ContentValues();
                values.put("fecha", fecha);
                values.put("hora", hora);
                values.put("ubicacion", ubicacion);

                long result = db.insert("historial", null, values);

                if (result != -1) {
                    res = 1;
                    Log.d("ModeloHistorial", getString(R.string.msgloginsert)+ fecha + " " + hora + " " + ubicacion);
                } else {
                    Log.e("ModeloHistorial", getString(R.string.msgloge));
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (db != null) db.close();
            }

            if (callback != null) {
                callback.onResultado(res);
            }
        });
    }

    // Obtiene todos los registros en segundo plano
    public void obtenerHistorial(Context context, HistorialListaCallback callback) {
        executor.execute(() -> {
            ArrayList<String> registros = new ArrayList<>();
            SQLiteDatabase db = null;
            Cursor cursor = null;

            try {
                db = getConn(context);
                cursor = db.rawQuery("SELECT fecha, hora, ubicacion FROM historial ORDER BY fecha DESC, hora DESC", null);

                if (cursor.moveToFirst()) {
                    do {
                        String fecha = cursor.getString(0);
                        String hora = cursor.getString(1);
                        String ubicacion = cursor.getString(2);
                        registros.add(fecha + ";" + hora + ";" + ubicacion);
                    } while (cursor.moveToNext());
                }
            } catch (Exception e) {
                Log.e("ModeloHistorial", getString(R.string.msglogerrorcatch), e);
            } finally {
                if (cursor != null) cursor.close();
                if (db != null) db.close();
            }

            if (callback != null) {
                callback.onHistorialRecibido(registros);
            }
        });
    }

    // Borra historial en segundo plano
    public void borrarHistorial(Context context, Runnable onFinish) {
        executor.execute(() -> {
            SQLiteDatabase db = null;
            try {
                db = getConn(context);
                db.delete("historial", null, null);
            } catch (Exception e) {
                Log.e("ModeloHistorial", getString(R.string.msglogdelete), e);
            } finally {
                if (db != null) db.close();
            }

            if (onFinish != null) {
                onFinish.run();
            }
        });
    }

    // Interfaces para callbacks
    public interface HistorialCallback {
        void onResultado(int resultado);
    }

    public interface HistorialListaCallback {
        void onHistorialRecibido(ArrayList<String> registros);
    }
}