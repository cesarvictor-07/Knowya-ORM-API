package com.knowya.knowya.controller;

import com.knowya.knowya.dto.ChatRequestDTO;
import com.knowya.knowya.dto.ChatResponseDTO;
import com.knowya.knowya.entity.Usuario;
import com.knowya.knowya.service.ChatService;
import com.knowya.knowya.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatService chatService;
    private final UsuarioService usuarioService;

    public ChatController(
            ChatService chatService,
            UsuarioService usuarioService
    ) {
        this.chatService = chatService;
        this.usuarioService = usuarioService;
    }

    private Usuario obtenerUsuarioAutenticado(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return usuarioService.obtenerPorEmail(authentication.getName()).orElse(null);
    }

    @GetMapping
    public ResponseEntity<List<ChatResponseDTO>> obtenerChats(
            Authentication authentication
    ) {
        Usuario usuario = obtenerUsuarioAutenticado(authentication);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<ChatResponseDTO> chats = chatService.obtenerChatsDTO(
                usuario.getIdUser()
        );

        return ResponseEntity.ok(chats);
    }

    @GetMapping("/{idChat}")
    public ResponseEntity<?> obtenerChat(
            @PathVariable Integer idChat,
            Authentication authentication
    ) {
        Usuario usuario = obtenerUsuarioAutenticado(authentication);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            ChatResponseDTO chat = chatService.obtenerChatDTO(
                    idChat,
                    usuario.getIdUser()
            );

            return ResponseEntity.ok(chat);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> crearChat(
            @RequestBody ChatRequestDTO solicitud,
            Authentication authentication
    ) {
        Usuario usuario = obtenerUsuarioAutenticado(authentication);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (solicitud == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El cuerpo de la solicitud es obligatorio."));
        }

        try {
            ChatResponseDTO creado = chatService.crearChatDTO(
                    usuario.getIdUser(),
                    solicitud.getIdOtroUsuario(),
                    solicitud.getActivo()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(creado);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/{idChat}")
    public ResponseEntity<?> actualizarChat(
            @PathVariable Integer idChat,
            @RequestBody ChatRequestDTO solicitud,
            Authentication authentication
    ) {
        Usuario usuario = obtenerUsuarioAutenticado(authentication);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (solicitud == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El cuerpo de la solicitud es obligatorio."));
        }

        try {
            ChatResponseDTO actualizado = chatService.actualizarChatDTO(
                    idChat,
                    usuario.getIdUser(),
                    solicitud.getActivo()
            );

            return ResponseEntity.ok(actualizado);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{idChat}")
    public ResponseEntity<?> eliminarChat(
            @PathVariable Integer idChat,
            Authentication authentication
    ) {
        Usuario usuario = obtenerUsuarioAutenticado(authentication);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            chatService.eliminarChatDeUsuario(idChat, usuario.getIdUser());
            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}