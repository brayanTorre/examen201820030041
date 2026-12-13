package com.example.directorioempleados.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.directorioempleados.R;
import com.example.directorioempleados.databinding.ItemEmpleadoBinding;
import com.example.directorioempleados.model.Empleado;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adaptador del listado de empleados con acciones de editar y eliminar. */
public class EmpleadoAdapter extends RecyclerView.Adapter<EmpleadoAdapter.EmpleadoViewHolder> {

    public interface OnEmpleadoAcciones {
        void onEditar(Empleado empleado);

        void onEliminar(Empleado empleado);
    }

    private final List<Empleado> empleados = new ArrayList<>();
    private final OnEmpleadoAcciones acciones;

    public EmpleadoAdapter(OnEmpleadoAcciones acciones) {
        this.acciones = acciones;
    }

    public void submitList(List<Empleado> nuevos) {
        empleados.clear();
        empleados.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EmpleadoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEmpleadoBinding binding = ItemEmpleadoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new EmpleadoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EmpleadoViewHolder holder, int position) {
        holder.bind(empleados.get(position), acciones);
    }

    @Override
    public int getItemCount() {
        return empleados.size();
    }

    static class EmpleadoViewHolder extends RecyclerView.ViewHolder {

        private final ItemEmpleadoBinding binding;

        EmpleadoViewHolder(ItemEmpleadoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Empleado empleado, OnEmpleadoAcciones acciones) {
            Context context = binding.getRoot().getContext();

            binding.textIniciales.setText(iniciales(empleado.getNombre()));
            binding.textNombre.setText(empleado.getNombre());
            binding.textCargo.setText(empleado.getCargo());

            if (empleado.tieneCoordenadas()) {
                binding.textUbicacion.setText(context.getString(
                        R.string.ubicacion_formato,
                        empleado.getLatitud(),
                        empleado.getLongitud()));
            } else {
                binding.textUbicacion.setText(R.string.sin_coordenadas);
            }

            binding.getRoot().setOnClickListener(v -> acciones.onEditar(empleado));
            binding.buttonEditar.setOnClickListener(v -> acciones.onEditar(empleado));
            binding.buttonEliminar.setOnClickListener(v -> acciones.onEliminar(empleado));
        }

        private String iniciales(String nombre) {
            if (nombre == null || nombre.trim().isEmpty()) {
                return "?";
            }
            String[] partes = nombre.trim().split("\\s+");
            StringBuilder resultado = new StringBuilder();
            for (String parte : partes) {
                if (!parte.isEmpty()) {
                    resultado.append(parte.substring(0, 1).toUpperCase(Locale.ROOT));
                }
                if (resultado.length() == 2) {
                    break;
                }
            }
            return resultado.length() == 0 ? "?" : resultado.toString();
        }
    }
}
