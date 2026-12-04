package com.example.listatareas20;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<Tarea> tareas = new ArrayList<>();
    private TareaAdapter adapter;
    private GestorTareas gestor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1) Cargamos las tareas guardadas
        gestor = new GestorTareas(this);
        tareas.addAll(gestor.cargar());

        // 2) Preparamos la lista
        RecyclerView listaTareas = findViewById(R.id.listaTareas);
        listaTareas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TareaAdapter(tareas, () -> gestor.guardar(tareas));
        listaTareas.setAdapter(adapter);

        // 3) Botón "Añadir tarea"
        Button botonAnadir = findViewById(R.id.botonAnadir);
        botonAnadir.setOnClickListener(v -> mostrarDialogoNuevaTarea());
    }

    private void mostrarDialogoNuevaTarea() {
        View vistaDialogo = getLayoutInflater().inflate(R.layout.dialogo_nueva_tarea, null);
        EditText campoNombre = vistaDialogo.findViewById(R.id.campoNombre);
        EditText campoDescripcion = vistaDialogo.findViewById(R.id.campoDescripcion);

        new AlertDialog.Builder(this)
                .setTitle("Nueva tarea")
                .setView(vistaDialogo)
                .setPositiveButton("Añadir", (dialogo, boton) -> {
                    String nombre = campoNombre.getText().toString().trim();
                    String descripcion = campoDescripcion.getText().toString().trim();
                    if (!nombre.isEmpty()) {
                        tareas.add(new Tarea(nombre, descripcion));
                        adapter.notifyItemInserted(tareas.size() - 1);
                        gestor.guardar(tareas);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}