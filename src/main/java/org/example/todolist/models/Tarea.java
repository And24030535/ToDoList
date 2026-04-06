package org.example.todolist.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Tarea {

    private String id;
    private String idUsuario;
    private String nombre;
    private String descripcion;
    private String status;
    private String fechaCreacion;
    private String fechaVencimiento;
    private List<String> categorias;

    public Tarea() {
        this.categorias = new ArrayList<>();
    }

    //GETTERS
    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public String getStatus() {
        return status;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<String> getCategorias() {
        return categorias;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    //SETTERS
    public void setId(String id) {
        this.id = id;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public void setStatus(String estatus) {
        this.status = estatus;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setCategorias(List<String> categorias) {
        this.categorias = categorias;
    }


}