package com.knowya.knowya.dto;

public class ConsultaSoporteRequestDTO {

    private String asunto;
    private String descripcion;
    private String estado;

    public ConsultaSoporteRequestDTO() {
    }

    public ConsultaSoporteRequestDTO(String asunto, String descripcion) {
        this(asunto, descripcion, null);
    }

    public ConsultaSoporteRequestDTO(String asunto, String descripcion, String estado) {
        this.asunto = asunto;
        this.descripcion = descripcion;
        this.estado = estado;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}