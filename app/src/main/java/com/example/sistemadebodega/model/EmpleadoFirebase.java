package com.example.sistemadebodega.model;

public class EmpleadoFirebase {
    private String id;
    private String nombreEmpleado;
    private String rol;

    public EmpleadoFirebase() {
    }

    public EmpleadoFirebase(String id, String nombreEmpleado, String rol) {
        this.id = id;
        this.nombreEmpleado = nombreEmpleado;
        this.rol = rol;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}