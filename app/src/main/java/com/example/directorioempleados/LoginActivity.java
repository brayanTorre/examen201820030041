package com.example.directorioempleados;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.directorioempleados.databinding.ActivityLoginBinding;
import com.example.directorioempleados.util.Validador;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

/** Pantalla de inicio de sesión con correo y contraseña de Firebase Authentication. */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();

        FirebaseUser usuarioActual = auth.getCurrentUser();
        if (usuarioActual != null) {
            abrirDirectorio();
            return;
        }

        binding.buttonIngresar.setOnClickListener(v -> iniciarSesion());
        binding.editContrasena.setOnEditorActionListener((v, actionId, event) -> {
            iniciarSesion();
            return true;
        });
    }

    private void iniciarSesion() {
        limpiarError();

        String correo = texto(binding.editCorreo);
        String contrasena = texto(binding.editContrasena);
        boolean valido = true;

        if (correo.isEmpty()) {
            binding.inputCorreo.setError(getString(R.string.error_correo_vacio));
            valido = false;
        } else if (!Validador.correoValido(correo)) {
            binding.inputCorreo.setError(getString(R.string.error_correo_invalido));
            valido = false;
        } else {
            binding.inputCorreo.setError(null);
        }

        if (contrasena.isEmpty()) {
            binding.inputContrasena.setError(getString(R.string.error_contrasena_vacia));
            valido = false;
        } else if (!Validador.contrasenaValida(contrasena)) {
            binding.inputContrasena.setError(getString(R.string.error_contrasena_corta));
            valido = false;
        } else {
            binding.inputContrasena.setError(null);
        }

        if (!valido) {
            return;
        }

        ocultarTeclado();
        setCargando(true);

        auth.signInWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, tarea -> {
                    if (isFinishing()) {
                        return;
                    }
                    setCargando(false);
                    if (tarea.isSuccessful()) {
                        abrirDirectorio();
                    } else {
                        mostrarError(mensajeError(tarea.getException()));
                    }
                });
    }

    private String mensajeError(Exception excepcion) {
        if (excepcion instanceof FirebaseAuthInvalidUserException) {
            return getString(R.string.error_usuario_no_existe);
        }
        if (excepcion instanceof FirebaseAuthInvalidCredentialsException) {
            return getString(R.string.error_credenciales);
        }
        if (excepcion instanceof FirebaseAuthException) {
            String codigo = ((FirebaseAuthException) excepcion).getErrorCode();
            if ("ERROR_TOO_MANY_REQUESTS".equals(codigo)) {
                return getString(R.string.error_intentos);
            }
            if ("ERROR_NETWORK_REQUEST_FAILED".equals(codigo)) {
                return getString(R.string.error_sin_conexion);
            }
        }
        String detalle = excepcion != null && excepcion.getMessage() != null
                ? excepcion.getMessage()
                : getString(R.string.error_desconocido);
        return getString(R.string.error_login, detalle);
    }

    private void setCargando(boolean cargando) {
        binding.progressLogin.setVisibility(cargando ? View.VISIBLE : View.GONE);
        binding.buttonIngresar.setEnabled(!cargando);
        binding.buttonIngresar.setText(cargando ? R.string.ingresando : R.string.btn_ingresar);
        binding.editCorreo.setEnabled(!cargando);
        binding.editContrasena.setEnabled(!cargando);
    }

    private void mostrarError(String mensaje) {
        binding.textError.setText(mensaje);
        binding.textError.setVisibility(View.VISIBLE);
    }

    private void limpiarError() {
        binding.textError.setText(null);
        binding.textError.setVisibility(View.GONE);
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

    private void abrirDirectorio() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
