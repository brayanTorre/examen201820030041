package com.example.directorioempleados.model;

/**
 * Empleado del directorio.
 *
 * <p>La clase tiene un constructor vacío y getters/setters porque Firebase
 * Realtime Database los necesita para convertir los nodos en objetos.</p>
 */
public class Empleado {

    private String id;
    private String nombre;
    private String cargo;
    private Double latitud;
    private Double longitud;

    /** Constructor requerido por Firebase. */
    public Empleado() {
    }

    public Empleado(String id, String nombre, String cargo, Double latitud, Double longitud) {
        this.id = id;
        this.nombre = nombre;
        this.cargo = cargo;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }

    public boolean tieneCoordenadas() {
        return latitud != null && longitud != null;
    }
}
