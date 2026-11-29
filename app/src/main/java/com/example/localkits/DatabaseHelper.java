/* Proyecto: LocalKits
 * Integrantes: David de la Vega Alonso & Enrique Joel Martínez Ruvalcaba
 * Carrera :Ingeniería en Computación y Sistemas
 * */
package com.example.localkits;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "localkits.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_NAME = "lugares";
    public static final String ID = "_id";
    public static final String NOMBRE = "nombre";
    public static final String DESCRIPCION = "descripcion";
    public static final String HORARIO = "horario";
    public static final String CATEGORIA = "categoria";
    public static final String UBICACION_ID = "ubicacion_id";

    public static final String TABLE_UBICACION = "ubicacion";
    public static final String UBICACION_PK = "_id";
    public static final String LATITUD = "latitud";
    public static final String LONGITUD = "longitud";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    private void creaTablas(SQLiteDatabase db) {
        db.execSQL("create table " + TABLE_UBICACION + " ("
                + UBICACION_PK + " integer primary key autoincrement, "
                + LATITUD + " real not null, "
                + LONGITUD + " real not null, "
                + "unique (" + LATITUD + ", " + LONGITUD + "))");

        db.execSQL("create table " + TABLE_NAME + " ("
                + ID + " integer primary key autoincrement, "
                + NOMBRE + " text, "
                + DESCRIPCION + " text, "
                + HORARIO + " text, "
                + CATEGORIA + " text, "
                + UBICACION_ID + " integer not null, "
                + "foreign key (" + UBICACION_ID + ") references "
                + TABLE_UBICACION + "(" + UBICACION_PK + "))");
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        creaTablas(db);

        agregaBase(db, "Chiltepín", "Menú del día y desayunos.",
                "9:00 -18:00", "corrida", 19.046557, -98.2167);
        agregaBase(db, "Los Cubiertos", "Comida mexicana y Menús del día.",
                "13:00-17:00", "corrida", 19.047521, -98.216543);
        agregaBase(db, "Domino's Pizza", "Restaurante de comida rápida donde venden pizzas.",
                "Cierra a la 1am", "rapida", 19.0513049, -98.2169165);
        agregaBase(db, "Wingstop", "Restaurante de comida rápida donde sirven alitas y bebidas.",
                "7:00 - 23:00", "rapida", 19.052496, -98.2196672);
        agregaBase(db, "Dos Piantaos", "Local de comida argentina (también se vende mercancía y productos importados).",
                "11:00 - 18:00", "extranjera", 19.047255, -98.215655);
        agregaBase(db, "Kori Tori Cafe", "Café, pan dulce, helado y postres.",
                "8:00 - 20:00", "cafes", 19.05008, -98.218444);
        agregaBase(db, "Bolis Caseros", "Bolis caseros en $15 vendidos por un compañero de Odontología llamado Roy, generalmente vende debajo del edificio C o camina por el campus central.\n(Próximamente se mostrará su información de contacto)",
                "10:00 - 15:00", "ventas", 19.0485, -98.2163);
        agregaBase(db, "Malangas y Gomitas", "Malangas en $35 y gomitas enchiladas en $15 vendidas por un compañero de ingeniería de software llamado Emilio, generalmente debajo del edificio C o en el centro de cómputo. \n(Próximamente se mostrará su información de contacto)",
                "Libre", "ventas", 19.0485, -98.2163);
        agregaBase(db, "Pits", "Zona de foodtrucks, hay varios puestos de diferentes tipos de comida.",
                "9:00-19:00", "otros", 19.047137, -98.215822);
    }

    private long obtenIdUbicacion(SQLiteDatabase db, double lat, double lng) {
        Cursor cursor = db.rawQuery(
                "SELECT " + UBICACION_PK + " FROM " + TABLE_UBICACION
                        + " WHERE " + LATITUD + " = ? AND " + LONGITUD + " = ?",
                new String[]{String.valueOf(lat), String.valueOf(lng)});
        long id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getLong(0);
        }
        cursor.close();

        if (id != -1) {
            return id;
        }

        ContentValues cv = new ContentValues();
        cv.put(LATITUD, lat);
        cv.put(LONGITUD, lng);
        return db.insert(TABLE_UBICACION, null, cv);
    }

    private void limpiaUbicacionesSinLugar(SQLiteDatabase db) {
        db.execSQL("delete from " + TABLE_UBICACION
                + " where " + UBICACION_PK + " not in (select " + UBICACION_ID
                + " from " + TABLE_NAME + ")");
    }

    private void agregaBase(SQLiteDatabase db, String nombre, String descripcion,
                            String horario, String categoria, double lat, double lng) {
        long ubicacionId = obtenIdUbicacion(db, lat, lng);

        ContentValues cv = new ContentValues();
        cv.put(NOMBRE, nombre);
        cv.put(DESCRIPCION, descripcion);
        cv.put(HORARIO, horario);
        cv.put(CATEGORIA, categoria);
        cv.put(UBICACION_ID, ubicacionId);
        db.insert(TABLE_NAME, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("alter table " + TABLE_NAME + " rename to lugares_old");
            creaTablas(db);
            db.execSQL("insert into " + TABLE_UBICACION + " (" + LATITUD + ", " + LONGITUD + ") "
                    + "select distinct " + LATITUD + ", " + LONGITUD + " from lugares_old");
            db.execSQL("insert into " + TABLE_NAME + " (" + ID + ", " + NOMBRE + ", "
                    + DESCRIPCION + ", " + HORARIO + ", " + CATEGORIA + ", " + UBICACION_ID + ") "
                    + "select o." + ID + ", o." + NOMBRE + ", o." + DESCRIPCION + ", o." + HORARIO
                    + ", o." + CATEGORIA + ", u." + UBICACION_PK + " from lugares_old o "
                    + "join " + TABLE_UBICACION + " u on u." + LATITUD + " = o." + LATITUD
                    + " and u." + LONGITUD + " = o." + LONGITUD);
            db.execSQL("drop table lugares_old");
        }
    }

    public long insertarLugar(Lugar lugar) {
        SQLiteDatabase db = getWritableDatabase();
        long ubicacionId = obtenIdUbicacion(db, lugar.getLatitud(), lugar.getLongitud());

        ContentValues cv = new ContentValues();
        cv.put(NOMBRE, lugar.getNombre());
        cv.put(DESCRIPCION, lugar.getDescripcion());
        cv.put(HORARIO, lugar.getHorario());
        cv.put(CATEGORIA, lugar.getCategoria());
        cv.put(UBICACION_ID, ubicacionId);
        return db.insert(TABLE_NAME, null, cv);
    }

    public int actualizarLugar(Lugar lugar) {
        SQLiteDatabase db = getWritableDatabase();
        long ubicacionId = obtenIdUbicacion(db, lugar.getLatitud(), lugar.getLongitud());

        ContentValues cv = new ContentValues();
        cv.put(NOMBRE, lugar.getNombre());
        cv.put(DESCRIPCION, lugar.getDescripcion());
        cv.put(HORARIO, lugar.getHorario());
        cv.put(UBICACION_ID, ubicacionId);
        int filas = db.update(TABLE_NAME, cv, ID + " = ?",
                new String[]{String.valueOf(lugar.getId())});
        limpiaUbicacionesSinLugar(db);
        return filas;
    }

    public int eliminarLugar(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int filas = db.delete(TABLE_NAME, ID + " = ?",
                new String[]{String.valueOf(id)});
        limpiaUbicacionesSinLugar(db);
        return filas;
    }

    public ArrayList<Lugar> getLugaresPorCategoria(String categoria) {
        ArrayList<Lugar> lista = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT l." + ID + ", l." + NOMBRE + ", l." + DESCRIPCION + ", l." + HORARIO + ", "
                        + "l." + CATEGORIA + ", u." + LATITUD + ", u." + LONGITUD
                        + " FROM " + TABLE_NAME + " l"
                        + " INNER JOIN " + TABLE_UBICACION + " u"
                        + " ON l." + UBICACION_ID + " = u." + UBICACION_PK
                        + " WHERE l." + CATEGORIA + " = ?"
                        + " ORDER BY l." + NOMBRE,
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