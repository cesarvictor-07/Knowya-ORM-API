package com.knowya.knowya.controller;

import com.knowya.knowya.dto.UsuarioRegistroDTO;
import com.knowya.knowya.dto.UsuarioResponseDTO;
import com.knowya.knowya.dto.UsuarioLoginDTO;
import com.knowya.knowya.dto.AuthResponseDTO;
import com.knowya.knowya.dto.UsuarioActualizacionDTO;
import com.knowya.knowya.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrar(
            @Valid @RequestBody UsuarioRegistroDTO datosUsuario) {

        try {
            UsuarioResponseDTO usuarioRegistrado =
                    usuarioService.registrar(datosUsuario);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(usuarioRegistrado);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody UsuarioLoginDTO datosLogin) {

        try {
            AuthResponseDTO respuesta =
                    usuarioService.login(datosLogin);

            return ResponseEntity.ok(respuesta);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> obtenerTodos() {
        List<UsuarioResponseDTO> usuarios =
                usuarioService.obtenerTodosDTO();

        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(
            @PathVariable Integer id) {

        return usuarioService.obtenerPorIdDTO(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/actual")
    public ResponseEntity<?> actualizar(
            Authentication authentication,
            @Valid @RequestBody UsuarioActualizacionDTO datosUsuario) {

        try {
            return usuarioService.actualizar(authentication.getName(), datosUsuario)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping(value = "/actual/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> subirAvatar(
            Authentication authentication,
            @RequestParam("imagen") MultipartFile imagen) {

        try {
            return usuarioService.actualizarAvatar(authentication.getName(), imagen)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IOException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Error al guardar la imagen en el servidor"));
        }
    }

    @DeleteMapping("/actual/avatar")
    public ResponseEntity<?> eliminarAvatar(Authentication authentication) {
        return usuarioService.eliminarAvatar(authentication.getName())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/actual")
    public ResponseEntity<Void> eliminar(Authentication authentication) {
        boolean eliminado = usuarioService.eliminar(authentication.getName());

        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> manejarTamanoExcedido(
            MaxUploadSizeExceededException ex) {
        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(Map.of("mensaje", "La imagen supera el tamaño máximo permitido de 25 MB"));
    }
}