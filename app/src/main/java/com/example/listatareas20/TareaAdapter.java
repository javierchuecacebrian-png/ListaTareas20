package com.example.listatareas20;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {

    private final List<Tarea> tareas;
    private final Runnable alCambiar;   // se ejecuta cuando algo cambia (para guardar)

    public TareaAdapter(List<Tarea> tareas, Runnable alCambiar) {
        this.tareas = tareas;
        this.alCambiar = alCambiar;
    }

    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkHecha;
        TextView textoNombre;
        TextView textoDescripcion;
        Button botonBorrar;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            checkHecha = itemView.findViewById(R.id.checkHecha);
            textoNombre = itemView.findViewById(R.id.textoNombre);
            textoDescripcion = itemView.findViewById(R.id.textoDescripcion);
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

        holder.checkHecha.setOnCheckedChangeListener(null);
        holder.checkHecha.setChecked(tarea.isHecha());
        aplicarTachado(holder, tarea.isHecha());

        holder.checkHecha.setOnCheckedChangeListener((boton, marcado) -> {
            tarea.setHecha(marcado);
            aplicarTachado(holder, marcado);
            alCambiar.run();   // guardamos
        });

        holder.botonBorrar.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                tareas.remove(pos);
                notifyItemRemoved(pos);
                alCambiar.run();   // guardamos
            }
        });
    }

    @Override
    public int getItemCount() {
        return tareas.size();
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