package com.knowya.knowya.dto;

public class ChatResponseDTO {
    private Integer idChat;
    private Integer idOtroUsuario;
    private String userName;
    private Boolean activo;
    private String avatar;

    public ChatResponseDTO(Integer idChat, Integer idOtroUsuario, String userName, Boolean activo, String avatar) {
        this.idChat = idChat;
        this.idOtroUsuario = idOtroUsuario;
        this.userName = userName;
        this.activo = activo;
        this.avatar = avatar;
    }

    public Integer getIdChat() {
        return idChat;
    }

    public Integer getIdOtroUsuario() {
        return idOtroUsuario;
    }

    public String getUserName() {
        return userName;
    }

    public Boolean getActivo() {
        return activo;
    }

    public String getAvatar() {
        return avatar;
    }
}
