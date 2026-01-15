package com.acdlt.luciernagas;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class ConexionSQLite extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "dbluciernagas";
    private static final int VERSION_BD = 1;

    private static final String TBL_USR =
            "CREATE TABLE usuarios (" +
                    "id TEXT PRIMARY KEY, " +
                    "contrasenia TEXT)";

    private static final String TBL_HISTORIAL =
            "CREATE TABLE historial (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "fecha TEXT, " +
                    "hora TEXT, " +
                    "ubicacion TEXT)";


    public ConexionSQLite(@Nullable Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TBL_USR);
        db.execSQL(TBL_HISTORIAL);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS usuarios");
        onCreate(db);
    }
}
