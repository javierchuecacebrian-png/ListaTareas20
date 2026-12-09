package com.example.listatareas20;

import android.content.Context;
import android.graphics.Paint;
import android.media.MediaPlayer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private final List<Tarea> tareas;
    private final Runnable alCambiar;
    private MediaPlayer reproductor;   // para escuchar las notas de voz

    public TareaAdapter(List<Tarea> tareas, Runnable alCambiar) {
        this.tareas = tareas;
        this.alCambiar = alCambiar;
    }

    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkHecha;
        TextView textoNombre;
        TextView textoDescripcion;
        Button botonReproducir;
        Button botonBorrar;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            checkHecha = itemView.findViewById(R.id.checkHecha);
            textoNombre = itemView.findViewById(R.id.textoNombre);
            textoDescripcion = itemView.findViewById(R.id.textoDescripcion);
            botonReproducir = itemView.findViewById(R.id.botonReproducir);
            botonBorrar = itemView.findViewById(R.id.botonBorrar);
        }
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tarea = tareas.get(position);

        holder.textoNombre.setText(tarea.getNombre());

        if (tarea.getDescripcion().isEmpty()) {
            holder.textoDescripcion.setVisibility(View.GONE);
        } else {
            holder.textoDescripcion.setVisibility(View.VISIBLE);
            holder.textoDescripcion.setText(tarea.getDescripcion());
        }

        // Botón ▶ solo si la tarea tiene audio
        if (tarea.tieneAudio()) {
            holder.botonReproducir.setVisibility(View.VISIBLE);
            holder.botonReproducir.setOnClickListener(v ->
                    reproducir(v.getContext(), tarea.getRutaAudio()));
        } else {
            holder.botonReproducir.setVisibility(View.GONE);
            holder.botonReproducir.setOnClickListener(null);
        }

        holder.checkHecha.setOnCheckedChangeListener(null);
        holder.checkHecha.setChecked(tarea.isHecha());
        aplicarTachado(holder, tarea.isHecha());

        holder.checkHecha.setOnCheckedChangeListener((boton, marcado) -> {
            tarea.setHecha(marcado);
            aplicarTachado(holder, marcado);
            alCambiar.run();   // guardamos
        });

        // Borrar con confirmación
        holder.botonBorrar.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            Tarea aBorrar = tareas.get(pos);

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Borrar tarea")
                    .setMessage("¿Seguro que quieres borrar \"" + aBorrar.getNombre() + "\"?")
                    .setPositiveButton("Borrar", (dialogo, boton) -> {
                        // Volvemos a buscar la posición por si la lista ha cambiado
                        int posActual = tareas.indexOf(aBorrar);
                        if (posActual == -1) return;

                        if (aBorrar.tieneAudio()) {
                            pararReproduccion();
                            new File(aBorrar.getRutaAudio()).delete();   // borramos también el audio
                        }
                        tareas.remove(posActual);
                        notifyItemRemoved(posActual);
                        alCambiar.run();   // guardamos
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() { return tareas.size(); }

    // Reproduce un audio (si ya sonaba otro, lo para primero)
    private void reproducir(Context context, String ruta) {
        pararReproduccion();
        reproductor = new MediaPlayer();
        try {
            reproductor.setDataSource(ruta);
            reproductor.prepare();
            reproductor.setOnCompletionListener(mp -> pararReproduccion());
            reproductor.start();
        } catch (IOException e) {
            Toast.makeText(context, "No se pudo reproducir el audio", Toast.LENGTH_SHORT).show();
            pararReproduccion();
        }
    }

    public void pararReproduccion() {
        if (reproductor != null) {
            reproductor.release();
            reproductor = null;
        }
    }

    private void aplicarTachado(TareaViewHolder holder, boolean hecha) {
        TextView nombre = holder.textoNombre;
        TextView descripcion = holder.textoDescripcion;

        if (hecha) {
            nombre.setPaintFlags(nombre.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            descripcion.setPaintFlags(descripcion.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(0.5f);
        } else {
            nombre.setPaintFlags(nombre.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            descripcion.setPaintFlags(descripcion.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(1f);
        }
    }
}