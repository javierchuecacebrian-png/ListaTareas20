package com.example.listatareas20;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private final List<Tarea> tareas = new ArrayList<>();
    private GestorTareas gestor;
    private TareaAdapter adapter;

    // --- Grabación de audio ---
    private FloatingActionButton botonGrabar;
    private MediaRecorder grabadora;
    private File archivoGrabando;
    private boolean grabando = false;

    // Pide el permiso del micrófono y, si lo da, empieza a grabar
    private final ActivityResultLauncher<String> pedirPermisoMicro =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    empezarGrabacion();
                } else {
                    Toast.makeText(this, "Sin permiso de micrófono no se puede grabar",
                            Toast.LENGTH_SHORT).show();
                }
            });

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

        // 4) Botón de grabar audio
        botonGrabar = findViewById(R.id.botonGrabar);
        botonGrabar.setOnClickListener(v -> pulsarGrabar());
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

    // ---------- GRABACIÓN ----------

    private void pulsarGrabar() {
        if (grabando) {
            pararGrabacion();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            empezarGrabacion();
        } else {
            pedirPermisoMicro.launch(Manifest.permission.RECORD_AUDIO);
        }
    }

    private void empezarGrabacion() {
        adapter.pararReproduccion();

        // El audio se guarda en la memoria interna de la app
        archivoGrabando = new File(getFilesDir(), "audio_" + System.currentTimeMillis() + ".m4a");

        grabadora = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                ? new MediaRecorder(this)
                : new MediaRecorder();
        grabadora.setAudioSource(MediaRecorder.AudioSource.MIC);
        grabadora.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        grabadora.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        grabadora.setOutputFile(archivoGrabando.getAbsolutePath());

        try {
            grabadora.prepare();
            grabadora.start();
            grabando = true;
            botonGrabar.setImageResource(R.drawable.ic_stop);
            Toast.makeText(this, "Grabando... pulsa otra vez para parar", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "No se pudo empezar a grabar", Toast.LENGTH_SHORT).show();
            grabadora.release();
            grabadora = null;
        }
    }

    private void pararGrabacion() {
        try {
            grabadora.stop();
        } catch (RuntimeException e) {
            // Pasa si la grabación ha sido demasiado corta: la descartamos
            archivoGrabando.delete();
            archivoGrabando = null;
        }
        grabadora.release();
        grabadora = null;
        grabando = false;
        botonGrabar.setImageResource(R.drawable.ic_mic);

        if (archivoGrabando != null) {
            // Creamos una "tarea" de tipo nota de voz y la guardamos como las demás
            String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
            tareas.add(new Tarea("🎤 Nota de voz", fecha, archivoGrabando.getAbsolutePath()));
            adapter.notifyItemInserted(tareas.size() - 1);
            gestor.guardar(tareas);
            archivoGrabando = null;
        }
    }

    // Si la app se va a segundo plano, paramos grabación y reproducción
    @Override
    protected void onStop() {
        super.onStop();
        if (grabando) {
            pararGrabacion();
        }
        adapter.pararReproduccion();
    }
}