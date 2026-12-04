package com.example.listatareas20;

public class Tarea {

    private String nombre;        // título de la tarea
    private String descripcion;   // qué hay que hacer
    private boolean hecha;        // true = hecha (tachada)

    public Tarea(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.hecha = false;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isHecha() {
        return hecha;
    }

    public void setHecha(boolean hecha) {
        this.hecha = hecha;
    }
}