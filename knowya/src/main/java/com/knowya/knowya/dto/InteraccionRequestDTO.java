package com.knowya.knowya.dto;

public class InteraccionRequestDTO {

    private Integer idUsuarioDestino;
    private String estado;

    public InteraccionRequestDTO() {
    }

    public InteraccionRequestDTO(Integer idUsuarioDestino, String estado) {
        this.idUsuarioDestino = idUsuarioDestino;
        this.estado = estado;
    }

    public Integer getIdUsuarioDestino() {
        return idUsuarioDestino;
    }

    public void setIdUsuarioDestino(Integer idUsuarioDestino) {
        this.idUsuarioDestino = idUsuarioDestino;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}