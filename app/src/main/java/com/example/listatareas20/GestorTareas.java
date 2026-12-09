package com.example.listatareas20;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// Clase que se encarga de GUARDAR y CARGAR las tareas en el móvil
public class GestorTareas {

    private static final String ARCHIVO = "tareas_guardadas";
    private static final String CLAVE = "lista_tareas";

    private final SharedPreferences prefs;

    public GestorTareas(Context context) {
        prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    // Convierte la lista de tareas en texto JSON y la guarda
    public void guardar(List<Tarea> tareas) {
        JSONArray array = new JSONArray();
        try {
            for (Tarea t : tareas) {
                JSONObject obj = new JSONObject();
                obj.put("nombre", t.getNombre());
                obj.put("descripcion", t.getDescripcion());
                obj.put("hecha", t.isHecha());
                // Ruta del audio (vacía si la tarea no tiene nota de voz)
                obj.put("audio", t.tieneAudio() ? t.getRutaAudio() : "");
                array.put(obj);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        prefs.edit().putString(CLAVE, array.toString()).apply();
    }

    // Lee el texto guardado y lo convierte otra vez en una lista de tareas
    public List<Tarea> cargar() {
        List<Tarea> tareas = new ArrayList<>();
        String texto = prefs.getString(CLAVE, "[]");
        try {
            JSONArray array = new JSONArray(texto);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String audio = obj.optString("audio", "");
                Tarea t = new Tarea(
                        obj.getString("nombre"),
                        obj.optString("descripcion", ""),
                        audio.isEmpty() ? null : audio
                );
                t.setHecha(obj.optBoolean("hecha", false));
                tareas.add(t);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return tareas;
    }
}