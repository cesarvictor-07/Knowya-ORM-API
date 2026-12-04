package com.knowya.knowya.service;

import com.knowya.knowya.dto.UsuarioResponseDTO;
import com.knowya.knowya.dto.UsuarioRegistroDTO;
import com.knowya.knowya.dto.UsuarioLoginDTO;
import com.knowya.knowya.dto.AuthResponseDTO;
import com.knowya.knowya.dto.UsuarioActualizacionDTO;
import com.knowya.knowya.security.JwtService;
import com.knowya.knowya.entity.Usuario;
import com.knowya.knowya.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class UsuarioService {

    private static final Set<String> TIPOS_IMAGEN_PERMITIDOS = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.upload.dir:uploads/avatars}")
    private String uploadDir;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> obtenerPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario guardar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public boolean eliminar(String emailAutenticado) {
        Optional<Usuario> resultado =
                usuarioRepository.findByEmail(emailAutenticado);

        if (resultado.isEmpty()) {
            return false;
        }

        Usuario usuario = resultado.get();
        borrarArchivoAnterior(usuario.getAvatar());
        usuarioRepository.delete(usuario);

        return true;
    }

    public boolean existePorId(Integer id) {
        return usuarioRepository.existsById(id);
    }

    public boolean existePorEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public boolean existePorUserName(String userName) {
        return usuarioRepository.existsByUserName(userName);
    }

    public UsuarioResponseDTO registrar(UsuarioRegistroDTO datosUsuario) {
        String email = datosUsuario.getEmail().trim();
        String userName = datosUsuario.getUserName().trim();

        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado");
        }

        if (usuarioRepository.existsByUserName(userName)) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setUserName(userName);
        usuario.setEmail(email);
        usuario.setPassword(
                passwordEncoder.encode(datosUsuario.getPassword()));

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return convertirAResponseDTO(usuarioGuardado);
    }

    public AuthResponseDTO login(UsuarioLoginDTO datosLogin) {
        Usuario usuario = usuarioRepository
                .findByEmail(datosLogin.getEmail().trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "El correo electrónico o la contraseña son incorrectos"
                ));

        if (!passwordEncoder.matches(
                datosLogin.getPassword(),
                usuario.getPassword())) {

            throw new IllegalArgumentException(
                    "El correo electrónico o la contraseña son incorrectos"
            );
        }

        String token = jwtService.generarToken(usuario.getEmail());
        UsuarioResponseDTO usuarioDTO = convertirAResponseDTO(usuario);

        return new AuthResponseDTO(token, usuarioDTO);
    }

    public List<UsuarioResponseDTO> obtenerTodosDTO() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirAResponseDTO)
                .toList();
    }

    public Optional<UsuarioResponseDTO> obtenerPorIdDTO(Integer id) {
        return usuarioRepository.findById(id)
                .map(this::convertirAResponseDTO);
    }

    public Optional<UsuarioResponseDTO> actualizar(
            String emailAutenticado,
            UsuarioActualizacionDTO datosUsuario) {

        Optional<Usuario> resultado =
                usuarioRepository.findByEmail(emailAutenticado);

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuarioExistente = resultado.get();
        Integer id = usuarioExistente.getIdUser();
        String email = datosUsuario.getEmail().trim();
        String userName = datosUsuario.getUserName().trim();

        if (usuarioRepository.existsByEmailAndIdUserNot(email, id)) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado");
        }

        if (usuarioRepository.existsByUserNameAndIdUserNot(userName, id)) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado");
        }

        usuarioExistente.setUserName(userName);
        usuarioExistente.setEmail(email);
        usuarioExistente.setDescripcion(datosUsuario.getDescripcion());

        Usuario usuarioActualizado =
                usuarioRepository.save(usuarioExistente);

        return Optional.of(convertirAResponseDTO(usuarioActualizado));
    }

    @Transactional
    public Optional<UsuarioResponseDTO> actualizarAvatar(
            String emailAutenticado,
            MultipartFile archivo) throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debes seleccionar una imagen válida");
        }

        String contentType = archivo.getContentType();
        if (contentType == null || !TIPOS_IMAGEN_PERMITIDOS.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Formato no soportado. Usa JPG, PNG, WEBP o GIF");
        }

        Optional<Usuario> resultado = usuarioRepository.findByEmail(emailAutenticado);
        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuario = resultado.get();

        Path directorioDestino = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(directorioDestino);

        String extension = obtenerExtension(archivo.getOriginalFilename(), contentType);
        String nombreArchivo = UUID.randomUUID() + extension;
        Path rutaArchivo = directorioDestino.resolve(nombreArchivo);

        Files.copy(archivo.getInputStream(), rutaArchivo, StandardCopyOption.REPLACE_EXISTING);

        borrarArchivoAnterior(usuario.getAvatar());

        usuario.setAvatar("/uploads/avatars/" + nombreArchivo);
        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        return Optional.of(convertirAResponseDTO(usuarioActualizado));
    }

    @Transactional
    public Optional<UsuarioResponseDTO> eliminarAvatar(String emailAutenticado) {
        Optional<Usuario> resultado = usuarioRepository.findByEmail(emailAutenticado);
        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuario = resultado.get();
        borrarArchivoAnterior(usuario.getAvatar());
        usuario.setAvatar(null);
        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        return Optional.of(convertirAResponseDTO(usuarioActualizado));
    }

    private void borrarArchivoAnterior(String fotoUrl) {
        if (fotoUrl == null || !fotoUrl.startsWith("/uploads/avatars/")) {
            return;
        }
        try {
            String nombreAnterior = fotoUrl.substring("/uploads/avatars/".length());
            Path rutaAnterior = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(nombreAnterior);
            Files.deleteIfExists(rutaAnterior);
        } catch (IOException ignored) {
        }
    }

    private String obtenerExtension(String nombreOriginal, String contentType) {
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            String ext = nombreOriginal.substring(nombreOriginal.lastIndexOf(".")).toLowerCase();
            if (List.of(".jpg", ".jpeg", ".png", ".webp", ".gif").contains(ext)) {
                return ext;
            }
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
    }

    private UsuarioResponseDTO convertirAResponseDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getIdUser(),
                usuario.getUserName(),
                usuario.getEmail(),
                usuario.getDescripcion(),
                usuario.getAvatar()
        );
    }
}