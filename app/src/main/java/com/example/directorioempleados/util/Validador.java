package com.example.directorioempleados.util;

import android.text.TextUtils;
import android.util.Patterns;

/**
 * Reglas de validación compartidas por el inicio de sesión y el formulario.
 * Se mantienen en una sola clase para que la validación del cliente coincida
 * con la de las reglas de Realtime Database.
 */
public final class Validador {

    public static final int NOMBRE_MIN = 2;
    public static final int NOMBRE_MAX = 60;
    public static final int CARGO_MIN = 2;
    public static final int CARGO_MAX = 80;
    public static final double LATITUD_MIN = -90.0;
    public static final double LATITUD_MAX = 90.0;
    public static final double LONGITUD_MIN = -180.0;
    public static final double LONGITUD_MAX = 180.0;

    private Validador() {
        // Clase de utilidades.
    }

    public static String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public static boolean correoValido(String correo) {
        String valor = limpiar(correo);
        return !TextUtils.isEmpty(valor) && Patterns.EMAIL_ADDRESS.matcher(valor).matches();
    }

    public static boolean contrasenaValida(String contrasena) {
        return contrasena != null && contrasena.length() >= 6;
    }

    public static boolean nombreValido(String nombre) {
        int longitud = limpiar(nombre).length();
        return longitud >= NOMBRE_MIN && longitud <= NOMBRE_MAX;
    }

    public static boolean cargoValido(String cargo) {
        int longitud = limpiar(cargo).length();
        return longitud >= CARGO_MIN && longitud <= CARGO_MAX;
    }

    /**
     * Convierte un texto en número aceptando coma o punto decimal.
     *
     * @return el número, o {@code null} si el texto no es un número válido.
     */
    public static Double parsearNumero(String texto) {
        String valor = limpiar(texto).replace(',', '.');
        if (valor.isEmpty()) {
            return null;
        }
        try {
            double numero = Double.parseDouble(valor);
            if (Double.isNaN(numero) || Double.isInfinite(numero)) {
                return null;
            }
            return numero;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean enRango(double valor, double minimo, double maximo) {
        return valor >= minimo && valor <= maximo;
    }

    public static Double coordenadaValida(String texto, double minimo, double maximo) {
        Double numero = parsearNumero(texto);
        if (numero == null || !enRango(numero, minimo, maximo)) {
            return null;
        }
        return numero;
    }
}
