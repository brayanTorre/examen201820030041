package com.example.directorioempleados;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.directorioempleados.databinding.ActivityEmpleadoFormBinding;
import com.example.directorioempleados.model.Empleado;
import com.example.directorioempleados.util.Validador;
import com.google.android.gms.tasks.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

/**
 * Formulario para crear y editar empleados. Si recibe el extra
 * {@link #EXTRA_EMPLEADO_ID} trabaja en modo edición; de lo contrario crea un
 * registro nuevo con una clave única generada por Realtime Database.
 */
public class EmpleadoFormActivity extends AppCompatActivity {

    public static final String EXTRA_EMPLEADO_ID = "empleado_id";

    private ActivityEmpleadoFormBinding binding;
    private DatabaseReference empleadosRef;
    private String empleadoId;
    private boolean esEdicion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEmpleadoFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            irAlLogin();
            return;
        }

        empleadosRef = FirebaseDatabase.getInstance().getReference("empleados");
        empleadoId = getIntent().getStringExtra(EXTRA_EMPLEADO_ID);
        esEdicion = empleadoId != null && !empleadoId.trim().isEmpty();

        binding.toolbarForm.setNavigationOnClickListener(v -> finish());
        binding.buttonGuardar.setOnClickListener(v -> guardar());
        binding.buttonEliminar.setOnClickListener(v -> confirmarEliminar());

        if (esEdicion) {
            binding.toolbarForm.setTitle(R.string.form_titulo_editar);
            binding.buttonEliminar.setVisibility(View.VISIBLE);
            cargarEmpleado();
        } else {
            binding.toolbarForm.setTitle(R.string.form_titulo_nuevo);
            binding.buttonEliminar.setVisibility(View.GONE);
            setCargando(false);
        }
    }

    private void cargarEmpleado() {
        setCargando(true);
        empleadosRef.child(empleadoId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isFinishing()) {
                    return;
                }
                Empleado empleado = snapshot.getValue(Empleado.class);
                if (empleado == null) {
                    Toast.makeText(EmpleadoFormActivity.this,
                            R.string.error_empleado_no_existe, Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                binding.editNombre.setText(empleado.getNombre());
                binding.editCargo.setText(empleado.getCargo());
                if (empleado.getLatitud() != null) {
                    binding.editLatitud.setText(String.format(Locale.US, "%.6f", empleado.getLatitud()));
                }
                if (empleado.getLongitud() != null) {
                    binding.editLongitud.setText(String.format(Locale.US, "%.6f", empleado.getLongitud()));
                }
                setCargando(false);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (isFinishing()) {
                    return;
                }
                setCargando(false);
                mostrarError(getString(R.string.error_carga,
                        error.getMessage() == null ? getString(R.string.error_desconocido) : error.getMessage()));
            }
        });
    }

    private void guardar() {
        binding.textErrorForm.setVisibility(View.GONE);
        if (!validarFormulario()) {
            mostrarError(getString(R.string.form_invalido));
            return;
        }

        String nombre = Validador.limpiar(texto(binding.editNombre));
        String cargo = Validador.limpiar(texto(binding.editCargo));
        Double latitud = Validador.parsearNumero(texto(binding.editLatitud));
        Double longitud = Validador.parsearNumero(texto(binding.editLongitud));

        Empleado empleado = new Empleado(null, nombre, cargo, latitud, longitud);

        ocultarTeclado();
        setCargando(true);

        if (esEdicion) {
            empleado.setId(empleadoId);
            empleadosRef.child(empleadoId).setValue(empleado)
                    .addOnCompleteListener(this, this::finalizarGuardado);
        } else {
            String nuevoId = empleadosRef.push().getKey();
            if (nuevoId == null) {
                setCargando(false);
                mostrarError(getString(R.string.error_guardar, getString(R.string.error_desconocido)));
                return;
            }
            empleado.setId(nuevoId);
            empleadosRef.child(nuevoId).setValue(empleado)
                    .addOnCompleteListener(this, this::finalizarGuardado);
        }
    }

    private void finalizarGuardado(Task<Void> tarea) {
        if (isFinishing()) {
            return;
        }
        if (tarea.isSuccessful()) {
            Toast.makeText(this, R.string.empleado_guardado, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            setCargando(false);
            mostrarError(getString(R.string.error_guardar, mensajeError(tarea.getException())));
        }
    }

    private boolean validarFormulario() {
        boolean valido = true;

        if (!Validador.nombreValido(texto(binding.editNombre))) {
            binding.inputNombre.setError(getString(R.string.error_nombre));
            valido = false;
        } else {
            binding.inputNombre.setError(null);
        }

        if (!Validador.cargoValido(texto(binding.editCargo))) {
            binding.inputCargo.setError(getString(R.string.error_cargo));
            valido = false;
        } else {
            binding.inputCargo.setError(null);
        }

        if (!validarCoordenada(binding.inputLatitud, binding.editLatitud,
                Validador.LATITUD_MIN, Validador.LATITUD_MAX,
                R.string.error_latitud_vacia, R.string.error_latitud_rango)) {
            valido = false;
        }

        if (!validarCoordenada(binding.inputLongitud, binding.editLongitud,
                Validador.LONGITUD_MIN, Validador.LONGITUD_MAX,
                R.string.error_longitud_vacia, R.string.error_longitud_rango)) {
            valido = false;
        }

        return valido;
    }

    private boolean validarCoordenada(TextInputLayout input, EditText editText,
                                      double minimo, double maximo,
                                      int errorVacia, int errorRango) {
        String valor = texto(editText);
        if (valor.isEmpty()) {
            input.setError(getString(errorVacia));
            return false;
        }
        Double numero = Validador.parsearNumero(valor);
        if (numero == null) {
            input.setError(getString(R.string.error_coordenada));
            return false;
        }
        if (!Validador.enRango(numero, minimo, maximo)) {
            input.setError(getString(errorRango));
            return false;
        }
        input.setError(null);
        return true;
    }

    private void confirmarEliminar() {
        if (!esEdicion) {
            return;
        }
        String nombre = texto(binding.editNombre);
        String mensaje = nombre.isEmpty()
                ? getString(R.string.eliminar_mensaje_generico)
                : getString(R.string.eliminar_mensaje, nombre);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.eliminar_titulo)
                .setMessage(mensaje)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, (dialogo, which) -> eliminar())
                .show();
    }

    private void eliminar() {
        setCargando(true);
        empleadosRef.child(empleadoId).removeValue().addOnCompleteListener(this, tarea -> {
            if (isFinishing()) {
                return;
            }
            if (tarea.isSuccessful()) {
                Toast.makeText(this, R.string.empleado_eliminado, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                setCargando(false);
                mostrarError(getString(R.string.error_eliminar,
                        mensajeError(tarea.getException())));
            }
        });
    }

    private void setCargando(boolean cargando) {
        binding.progressForm.setVisibility(cargando ? View.VISIBLE : View.GONE);
        binding.buttonGuardar.setEnabled(!cargando);
        binding.buttonGuardar.setText(cargando ? R.string.guardando : R.string.btn_guardar);
        binding.buttonEliminar.setEnabled(!cargando && esEdicion);
    }

    private void mostrarError(String mensaje) {
        binding.textErrorForm.setText(mensaje);
        binding.textErrorForm.setVisibility(View.VISIBLE);
    }

    private void ocultarTeclado() {
        View foco = getCurrentFocus();
        if (foco == null) {
            foco = binding.getRoot();
        }
        InputMethodManager inmm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (inmm != null) {
            inmm.hideSoftInputFromWindow(foco.getWindowToken(), 0);
        }
    }

    private String texto(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private String mensajeError(Exception excepcion) {
        if (excepcion != null && excepcion.getMessage() != null) {
            return excepcion.getMessage();
        }
        return getString(R.string.error_desconocido);
    }

    private void irAlLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
