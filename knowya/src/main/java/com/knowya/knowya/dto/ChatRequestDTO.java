package com.knowya.knowya.dto;

public class ChatRequestDTO {

    private Integer idOtroUsuario;
    private Boolean activo;

    public ChatRequestDTO() {
    }

    public ChatRequestDTO(Integer idOtroUsuario, Boolean activo) {
        this.idOtroUsuario = idOtroUsuario;
        this.activo = activo;
    }

    public Integer getIdOtroUsuario() {
        return idOtroUsuario;
    }

    public void setIdOtroUsuario(Integer idOtroUsuario) {
        this.idOtroUsuario = idOtroUsuario;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}