package com.knowya.knowya.service;

import com.knowya.knowya.dto.ChatResponseDTO;
import com.knowya.knowya.entity.Chat;
import com.knowya.knowya.entity.Usuario;
import com.knowya.knowya.repository.ChatRepository;
import com.knowya.knowya.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final UsuarioRepository usuarioRepository;

    public ChatService(ChatRepository chatRepository, UsuarioRepository usuarioRepository) {
        this.chatRepository = chatRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Chat> obtenerTodos() {
        return chatRepository.findAll();
    }

    public Optional<Chat> obtenerPorId(Integer id) {
        return chatRepository.findById(id);
    }

    public Chat guardar(Chat chat) {
        return chatRepository.save(chat);
    }

    public boolean eliminar(Integer id) {
        if (!chatRepository.existsById(id)) {
            return false;
        }

        chatRepository.deleteById(id);
        return true;
    }

    public List<Chat> obtenerChatsPorUsuario(Integer idUsuario) {
        return chatRepository
                .findByUsuario1_IdUserOrUsuario2_IdUser(
                        idUsuario, idUsuario
                );
    }

    public Optional<Chat> obtenerChatEntreUsuarios(
            Integer idUsuario1,
            Integer idUsuario2
    ) {
        return chatRepository
                .findByUsuario1_IdUserAndUsuario2_IdUserOrUsuario1_IdUserAndUsuario2_IdUser(
                        idUsuario1, idUsuario2,
                        idUsuario2, idUsuario1
                );
    }

    public boolean existeChatEntreUsuarios(
            Integer idUsuario1,
            Integer idUsuario2
    ) {
        return chatRepository
                .existsByUsuario1_IdUserAndUsuario2_IdUserOrUsuario1_IdUserAndUsuario2_IdUser(
                        idUsuario1, idUsuario2,
                        idUsuario2, idUsuario1
                );
    }

    @Transactional(readOnly = true)
    public List<ChatResponseDTO> obtenerChatsDTO(Integer idUsuario) {
        List<Chat> chats = obtenerChatsPorUsuario(idUsuario);

        return chats.stream()
                .map(chat -> convertirDTO(chat, idUsuario))
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatResponseDTO obtenerChatDTO(
            Integer idChat,
            Integer idUsuario
    ) {
        Chat chat = obtenerYValidarParticipacion(idChat, idUsuario);
        return convertirDTO(chat, idUsuario);
    }

    @Transactional
    public ChatResponseDTO crearChatDTO(
            Integer idUsuarioActual,
            Integer idOtroUsuario,
            Boolean activo
    ) {
        if (idUsuarioActual == null || idOtroUsuario == null) {
            throw new IllegalArgumentException(
                    "El identificador del otro usuario es obligatorio."
            );
        }

        if (idUsuarioActual.equals(idOtroUsuario)) {
            throw new IllegalArgumentException(
                    "No puedes crear un chat contigo mismo."
            );
        }

        Usuario usuario1 = usuarioRepository.findById(idUsuarioActual)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario autenticado no existe."
                ));

        Usuario usuario2 = usuarioRepository.findById(idOtroUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario destinatario no existe."
                ));

        if (existeChatEntreUsuarios(idUsuarioActual, idOtroUsuario)) {
            throw new IllegalStateException(
                    "Ya existe un chat entre estos usuarios."
            );
        }

        Chat nuevoChat = new Chat();
        nuevoChat.setUsuario1(usuario1);
        nuevoChat.setUsuario2(usuario2);
        nuevoChat.setActivo(activo != null ? activo : true);

        Chat chatGuardado = chatRepository.save(nuevoChat);
        return convertirDTO(chatGuardado, idUsuarioActual);
    }

    @Transactional
    public ChatResponseDTO actualizarChatDTO(
            Integer idChat,
            Integer idUsuario,
            Boolean activo
    ) {
        if (activo == null) {
            throw new IllegalArgumentException(
                    "El campo 'activo' es obligatorio para actualizar el chat."
            );
        }

        Chat chat = obtenerYValidarParticipacion(idChat, idUsuario);
        chat.setActivo(activo);

        Chat chatActualizado = chatRepository.save(chat);
        return convertirDTO(chatActualizado, idUsuario);
    }

    @Transactional
    public void eliminarChatDeUsuario(Integer idChat, Integer idUsuario) {
        Chat chat = obtenerYValidarParticipacion(idChat, idUsuario);
        chatRepository.delete(chat);
    }

    private Chat obtenerYValidarParticipacion(Integer idChat, Integer idUsuario) {
        if (idChat == null || idUsuario == null) {
            throw new IllegalArgumentException(
                    "Los identificadores del chat y del usuario son obligatorios."
            );
        }

        Chat chat = chatRepository.findById(idChat)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El chat solicitado no existe."
                ));

        boolean esUsuario1 = chat.getUsuario1()
                .getIdUser().equals(idUsuario);

        boolean esUsuario2 = chat.getUsuario2()
                .getIdUser().equals(idUsuario);

        if (!esUsuario1 && !esUsuario2) {
            throw new IllegalStateException(
                    "No tienes permiso para acceder a este chat."
            );
        }

        return chat;
    }

    private ChatResponseDTO convertirDTO(Chat chat, Integer idUsuario) {
        boolean esUsuario1 = chat.getUsuario1()
                .getIdUser().equals(idUsuario);

        var otroUsuario = esUsuario1
                ? chat.getUsuario2()
                : chat.getUsuario1();

        return new ChatResponseDTO(
                chat.getIdChat(),
                otroUsuario.getIdUser(),
                otroUsuario.getUserName(),
                chat.getActivo(),
                otroUsuario.getAvatar()
        );
    }
}