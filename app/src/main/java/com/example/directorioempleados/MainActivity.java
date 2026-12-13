package com.example.directorioempleados;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.directorioempleados.adapter.EmpleadoAdapter;
import com.example.directorioempleados.databinding.ActivityMainBinding;
import com.example.directorioempleados.model.Empleado;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Listado principal del directorio con las operaciones de lectura y eliminación. */
public class MainActivity extends AppCompatActivity implements EmpleadoAdapter.OnEmpleadoAcciones {

    private ActivityMainBinding binding;
    private FirebaseAuth auth;
    private DatabaseReference empleadosRef;
    private EmpleadoAdapter adapter;
    private ValueEventListener empleadosListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        auth = FirebaseAuth.getInstance();
        empleadosRef = FirebaseDatabase.getInstance().getReference("empleados");

        adapter = new EmpleadoAdapter(this);
        binding.recyclerEmpleados.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerEmpleados.setAdapter(adapter);

        binding.fabAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(this, EmpleadoFormActivity.class);
            startActivity(intent);
        });

        crearListener();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (auth.getCurrentUser() == null) {
            irAlLogin();
            return;
        }
        binding.progressLista.setVisibility(View.VISIBLE);
        empleadosRef.addValueEventListener(empleadosListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (empleadosRef != null && empleadosListener != null) {
            empleadosRef.removeEventListener(empleadosListener);
        }
    }

    private void crearListener() {
        empleadosListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Empleado> empleados = new ArrayList<>();
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    Empleado empleado = hijo.getValue(Empleado.class);
                    if (empleado == null) {
                        continue;
                    }
                    if (empleado.getId() == null || empleado.getId().trim().isEmpty()) {
                        empleado.setId(hijo.getKey());
                    }
                    empleados.add(empleado);
                }

                empleados.sort((a, b) -> {
                    String nombreA = a.getNombre() == null ? "" : a.getNombre();
                    String nombreB = b.getNombre() == null ? "" : b.getNombre();
                    return nombreA.compareToIgnoreCase(nombreB);
                });

                adapter.submitList(empleados);
                binding.progressLista.setVisibility(View.GONE);
                actualizarEstadoVacio(empleados.isEmpty());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressLista.setVisibility(View.GONE);
                binding.emptyState.setVisibility(View.GONE);
                if (error.getCode() == DatabaseError.PERMISSION_DENIED) {
                    mostrarToast(getString(R.string.error_permiso));
                } else {
                    mostrarToast(getString(R.string.error_carga, mensajeError(error.toException())));
                }
            }
        };
    }

    private void actualizarEstadoVacio(boolean vacio) {
        binding.emptyState.setVisibility(vacio ? View.VISIBLE : View.GONE);
        binding.recyclerEmpleados.setVisibility(vacio ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_mapa) {
            startActivity(new Intent(this, MapaActivity.class));
            return true;
        }
        if (id == R.id.action_datos_prueba) {
            confirmarDatosPrueba();
            return true;
        }
        if (id == R.id.action_cerrar_sesion) {
            confirmarCerrarSesion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onEditar(Empleado empleado) {
        Intent intent = new Intent(this, EmpleadoFormActivity.class);
        intent.putExtra(EmpleadoFormActivity.EXTRA_EMPLEADO_ID, empleado.getId());
        startActivity(intent);
    }

    @Override
    public void onEliminar(Empleado empleado) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.eliminar_titulo)
                .setMessage(getString(R.string.eliminar_mensaje, empleado.getNombre()))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, (dialogo, which) -> eliminarEmpleado(empleado))
                .show();
    }

    private void eliminarEmpleado(Empleado empleado) {
        if (empleado.getId() == null) {
            return;
        }
        empleadosRef.child(empleado.getId()).removeValue()
                .addOnCompleteListener(this, tarea -> {
                    if (isFinishing()) {
                        return;
                    }
                    if (tarea.isSuccessful()) {
                        mostrarToast(getString(R.string.empleado_eliminado));
                    } else {
                        mostrarToast(getString(R.string.error_eliminar,
                                mensajeError(tarea.getException())));
                    }
                });
    }

    private void confirmarDatosPrueba() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.datos_prueba_titulo)
                .setMessage(R.string.datos_prueba_mensaje)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.cargar, (dialogo, which) -> cargarDatosPrueba())
                .show();
    }

    private void cargarDatosPrueba() {
        Map<String, Object> datos = new HashMap<>();
        datos.put("demo_ana", new Empleado(
                "demo_ana", "Ana Lucía Gómez", "Gerente de Operaciones", 19.432608, -99.133209));
        datos.put("demo_carlos", new Empleado(
                "demo_carlos", "Carlos Ramírez", "Desarrollador Android", 19.411416, -99.170450));
        datos.put("demo_maria", new Empleado(
                "demo_maria", "María Fernanda Torres", "Analista de Datos", 19.450870, -99.183620));

        empleadosRef.updateChildren(datos).addOnCompleteListener(this, tarea -> {
            if (isFinishing()) {
                return;
            }
            if (tarea.isSuccessful()) {
                mostrarToast(getString(R.string.datos_prueba_ok));
            } else {
                mostrarToast(getString(R.string.error_datos_prueba,
                        mensajeError(tarea.getException())));
            }
        });
    }

    private void confirmarCerrarSesion() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cerrar_sesion_titulo)
                .setMessage(R.string.cerrar_sesion_mensaje)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.salir, (dialogo, which) -> {
                    auth.signOut();
                    mostrarToast(getString(R.string.sesion_cerrada));
                    irAlLogin();
                })
                .show();
    }

    private void irAlLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String mensajeError(Exception excepcion) {
        if (excepcion != null && excepcion.getMessage() != null) {
            return excepcion.getMessage();
        }
        return getString(R.string.error_desconocido);
    }

    private void mostrarToast(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }
}
