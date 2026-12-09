package com.example.listatareas20;

public class Tarea {

    private String nombre;        // título de la tarea
    private String descripcion;   // qué hay que hacer
    private boolean hecha;        // true = hecha (tachada)
    private String rutaAudio;     // ruta del archivo de audio (null si no tiene)

    // Tarea normal (sin audio)
    public Tarea(String nombre, String descripcion) {
        this(nombre, descripcion, null);
    }

    // Tarea con audio (nota de voz)
    public Tarea(String nombre, String descripcion, String rutaAudio) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.rutaAudio = rutaAudio;
        this.hecha = false;
    }

    public String getNombre() { return nombre; }

    public String getDescripcion() { return descripcion; }

    public boolean isHecha() { return hecha; }

    public void setHecha(boolean hecha) { this.hecha = hecha; }

    public String getRutaAudio() { return rutaAudio; }

    public boolean tieneAudio() { return rutaAudio != null && !rutaAudio.isEmpty(); }
}