package com.example.localkits;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "localkits.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "lugares";
    public static final String ID = "_id";
    public static final String NOMBRE = "nombre";
    public static final String DESCRIPCION = "descripcion";
    public static final String HORARIO = "horario";
    public static final String CATEGORIA = "categoria";
    public static final String LATITUD = "latitud";
    public static final String LONGITUD = "longitud";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table " + TABLE_NAME + " ("
                + ID + " integer primary key autoincrement, "
                + NOMBRE + " text, "
                + DESCRIPCION + " text, "
                + HORARIO + " text, "
                + CATEGORIA + " text, "
                + LATITUD + " real, "
                + LONGITUD + " real)");

        // Datos de prueba. Las coordenadas son aproximadas, cámbialas por las reales.
        agregaBase(db, "Comedor de ejemplo", "Menú del día con sopa, guisado y agua.",
                "13:00 - 17:00", "corrida", 19.0535, -98.2125);
        agregaBase(db, "Hamburguesas de ejemplo", "Hamburguesas y papas a buen precio.",
                "12:00 - 22:00", "rapida", 19.0522, -98.2140);
        agregaBase(db, "Sushi de ejemplo", "Rollos y ramen cerca de la uni.",
                "13:00 - 21:00", "extranjera", 19.0548, -98.2110);
        agregaBase(db, "Café de ejemplo", "Café, pan dulce y postres.",
                "8:00 - 20:00", "cafes", 19.0530, -98.2132);
        agregaBase(db, "Venta de estudiantes de ejemplo", "Gelatinas y tortas hechas por estudiantes.",
                "10:00 - 15:00", "ventas", 19.0540, -98.2118);
        agregaBase(db, "Otro lugar de ejemplo", "Lugar que no entra en las demás secciones.",
                "9:00 - 19:00", "otros", 19.0515, -98.2150);
    }

    private void agregaBase(SQLiteDatabase db, String nombre, String descripcion,
                            String horario, String categoria, double lat, double lng) {
        ContentValues cv = new ContentValues();
        cv.put(NOMBRE, nombre);
        cv.put(DESCRIPCION, descripcion);
        cv.put(HORARIO, horario);
        cv.put(CATEGORIA, categoria);
        cv.put(LATITUD, lat);
        cv.put(LONGITUD, lng);
        db.insert(TABLE_NAME, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("drop table if exists " + TABLE_NAME);
        onCreate(db);
    }

    public long insertarLugar(Lugar lugar) {
        ContentValues cv = new ContentValues();
        cv.put(NOMBRE, lugar.getNombre());
        cv.put(DESCRIPCION, lugar.getDescripcion());
        cv.put(HORARIO, lugar.getHorario());
        cv.put(CATEGORIA, lugar.getCategoria());
        cv.put(LATITUD, lugar.getLatitud());
        cv.put(LONGITUD, lugar.getLongitud());
        return getWritableDatabase().insert(TABLE_NAME, null, cv);
    }

    public int actualizarLugar(Lugar lugar) {
        ContentValues cv = new ContentValues();
        cv.put(NOMBRE, lugar.getNombre());
        cv.put(DESCRIPCION, lugar.getDescripcion());
        cv.put(HORARIO, lugar.getHorario());
        cv.put(LATITUD, lugar.getLatitud());
        cv.put(LONGITUD, lugar.getLongitud());
        return getWritableDatabase().update(TABLE_NAME, cv, ID + " = ?",
                new String[]{String.valueOf(lugar.getId())});
    }

    public int eliminarLugar(long id) {
        return getWritableDatabase().delete(TABLE_NAME, ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public ArrayList<Lugar> getLugaresPorCategoria(String categoria) {
        ArrayList<Lugar> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT " + ID + ", " + NOMBRE + ", " + DESCRIPCION + ", " + HORARIO + ", "
                        + CATEGORIA + ", " + LATITUD + ", " + LONGITUD
                        + " FROM " + TABLE_NAME
                        + " WHERE " + CATEGORIA + " = ?"
                        + " ORDER BY " + NOMBRE,
                new String[]{categoria});

        while (cursor.moveToNext()) {
            lista.add(new Lugar(
                    cursor.getLong(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getDouble(5),
                    cursor.getDouble(6)
            ));
        }
        cursor.close();
        return lista;
    }
}