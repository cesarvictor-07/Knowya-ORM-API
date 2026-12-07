package com.knowya.knowya.controller;

import com.knowya.knowya.dto.InteraccionRequestDTO;
import com.knowya.knowya.dto.InteraccionResponseDTO;
import com.knowya.knowya.entity.Interaccion;
import com.knowya.knowya.entity.Usuario;
import com.knowya.knowya.repository.UsuarioRepository;
import com.knowya.knowya.service.InteraccionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interacciones")
public class InteraccionController {

    private final InteraccionService interaccionService;
    private final UsuarioRepository usuarioRepository;

    public InteraccionController(
            InteraccionService interaccionService,
            UsuarioRepository usuarioRepository) {

        this.interaccionService = interaccionService;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario obtenerUsuarioAutenticado(
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new IllegalStateException(
                    "El usuario no está autenticado."
            );
        }

        String email = authentication.getName();

        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException(
                        "No se ha encontrado el usuario autenticado."
                ));
    }

    @GetMapping
    public ResponseEntity<List<InteraccionResponseDTO>> obtenerTodas() {
        return ResponseEntity.ok(interaccionService.obtenerTodasDTO());
    }

    @GetMapping("/{idInteraccion:\\d+}")
    public ResponseEntity<?> obtenerPorId(
            @PathVariable Integer idInteraccion,
            Authentication authentication) {

        try {
            Usuario usuarioAutenticado =
                    obtenerUsuarioAutenticado(authentication);

            InteraccionResponseDTO dto =
                    interaccionService.obtenerPorIdDTO(
                            idInteraccion,
                            usuarioAutenticado.getIdUser()
                    );

            return ResponseEntity.ok(dto);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> crearInteraccion(
            @RequestBody InteraccionRequestDTO solicitud,
            Authentication authentication) {

        if (solicitud == null || solicitud.getIdUsuarioDestino() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El campo 'idUsuarioDestino' es obligatorio."));
        }

        return mostrarInteres(solicitud.getIdUsuarioDestino(), authentication);
    }

    @PostMapping("/{idDestino:\\d+}")
    public ResponseEntity<?> mostrarInteres(
            @PathVariable Integer idDestino,
            Authentication authentication) {

        try {
            Usuario usuarioAutenticado =
                    obtenerUsuarioAutenticado(authentication);

            Interaccion interaccion =
                    interaccionService.mostrarInteres(
                            usuarioAutenticado.getIdUser(),
                            idDestino
                    );

            Usuario usuarioDestino =
                    interaccion.getUsuarioDestino();

            InteraccionResponseDTO respuesta =
                    new InteraccionResponseDTO(
                            interaccion.getIdInteraccion(),
                            usuarioDestino.getIdUser(),
                            usuarioDestino.getUserName(),
                            interaccion.getFechaInteraccion(),
                            interaccion.getEstado()
                    );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(respuesta);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/{idInteraccion:\\d+}")
    public ResponseEntity<?> actualizarInteraccion(
            @PathVariable Integer idInteraccion,
            @RequestBody InteraccionRequestDTO solicitud,
            Authentication authentication) {

        if (solicitud == null || solicitud.getEstado() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "El campo 'estado' es obligatorio (ACTIVA o RETIRADA)."));
        }

        try {
            Usuario usuarioAutenticado =
                    obtenerUsuarioAutenticado(authentication);

            InteraccionResponseDTO actualizada =
                    interaccionService.actualizarEstado(
                            idInteraccion,
                            usuarioAutenticado.getIdUser(),
                            solicitud.getEstado()
                    );

            return ResponseEntity.ok(actualizada);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{idDestino:\\d+}")
    public ResponseEntity<?> retirarInteres(
            @PathVariable Integer idDestino,
            Authentication authentication) {

        try {
            Usuario usuarioAutenticado =
                    obtenerUsuarioAutenticado(authentication);

            interaccionService.retirarInteres(
                    usuarioAutenticado.getIdUser(),
                    idDestino
            );

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/id/{idInteraccion:\\d+}")
    public ResponseEntity<?> eliminarInteraccionPorId(
            @PathVariable Integer idInteraccion,
            Authentication authentication) {

        try {
            Usuario usuarioAutenticado =
                    obtenerUsuarioAutenticado(authentication);

            interaccionService.eliminarPorId(
                    idInteraccion,
                    usuarioAutenticado.getIdUser()
            );

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/enviadas")
    public ResponseEntity<List<InteraccionResponseDTO>>
    obtenerEnviadas(Authentication authentication) {

        Usuario usuarioAutenticado =
                obtenerUsuarioAutenticado(authentication);

        List<InteraccionResponseDTO> interacciones =
                interaccionService.obtenerEnviadasDTO(
                        usuarioAutenticado.getIdUser()
                );

        return ResponseEntity.ok(interacciones);
    }

    @GetMapping("/recibidas")
    public ResponseEntity<List<InteraccionResponseDTO>>
    obtenerRecibidas(Authentication authentication) {

        Usuario usuarioAutenticado =
                obtenerUsuarioAutenticado(authentication);

        List<InteraccionResponseDTO> interacciones =
                interaccionService.obtenerRecibidasDTO(
                        usuarioAutenticado.getIdUser()
                );

        return ResponseEntity.ok(interacciones);
    }
}