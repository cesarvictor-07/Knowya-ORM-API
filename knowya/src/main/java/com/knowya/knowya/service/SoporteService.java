package com.knowya.knowya.service;

import com.knowya.knowya.dto.SoporteRequestDTO;
import com.knowya.knowya.entity.Soporte;
import com.knowya.knowya.repository.SoporteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SoporteService {

    private final SoporteRepository soporteRepository;

    public SoporteService(SoporteRepository soporteRepository) {
        this.soporteRepository = soporteRepository;
    }

    public List<Soporte> obtenerTodos() {
        return soporteRepository.findAll();
    }

    public Optional<Soporte> obtenerPorId(Integer id) {
        return soporteRepository.findById(id);
    }

    public Optional<Soporte> obtenerContactoPredeterminado() {
        return soporteRepository.findFirstByOrderByIdSupportAsc();
    }

    @Transactional
    public Soporte crear(SoporteRequestDTO datos) {
        validarDatos(datos);

        Soporte soporte = new Soporte();
        soporte.setNombre(datos.getNombre().trim());
        soporte.setEmail(datos.getEmail().trim());
        soporte.setTelefono(
                datos.getTelefono() != null && !datos.getTelefono().isBlank()
                        ? datos.getTelefono().trim()
                        : null
        );

        return soporteRepository.save(soporte);
    }

    @Transactional
    public Optional<Soporte> actualizar(Integer id, SoporteRequestDTO datos) {
        validarDatos(datos);

        Optional<Soporte> resultado = soporteRepository.findById(id);
        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        Soporte soporte = resultado.get();
        soporte.setNombre(datos.getNombre().trim());
        soporte.setEmail(datos.getEmail().trim());
        soporte.setTelefono(
                datos.getTelefono() != null && !datos.getTelefono().isBlank()
                        ? datos.getTelefono().trim()
                        : null
        );

        return Optional.of(soporteRepository.save(soporte));
    }

    @Transactional
    public boolean eliminar(Integer id) {
        if (!soporteRepository.existsById(id)) {
            return false;
        }
        soporteRepository.deleteById(id);
        return true;
    }

    private void validarDatos(SoporteRequestDTO datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Los datos de soporte son obligatorios.");
        }
        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de soporte es obligatorio.");
        }
        if (datos.getNombre().trim().length() > 60) {
            throw new IllegalArgumentException("El nombre no puede superar los 60 caracteres.");
        }
        if (datos.getEmail() == null || datos.getEmail().isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        if (datos.getEmail().trim().length() > 80) {
            throw new IllegalArgumentException("El correo electrónico no puede superar los 80 caracteres.");
        }
        if (datos.getTelefono() != null && datos.getTelefono().trim().length() > 20) {
            throw new IllegalArgumentException("El teléfono no puede superar los 20 caracteres.");
        }
    }
}