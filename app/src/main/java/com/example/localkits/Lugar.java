/* Proyecto: LocalKits
 * Integrantes: David de la Vega Alonso & Enrique Joel Martínez Ruvalcaba
 * Carrera :Ingeniería en Computación y Sistemas
 * */
package com.example.localkits;

public class Lugar {
    private long id;
    private String nombre;
    private String descripcion;
    private String horario;
    private String categoria;
    private double latitud;
    private double longitud;
    private float distanciaMetros = -1;

    public Lugar(long id, String nombre, String descripcion, String horario,
                 String categoria, double latitud, double longitud) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.horario = horario;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getHorario() { return horario; }
    public String getCategoria() { return categoria; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public float getDistanciaMetros() { return distanciaMetros; }
    public void setDistanciaMetros(float distanciaMetros) { this.distanciaMetros = distanciaMetros; }
}