package com.daw.agrot.services;

import com.daw.agrot.entities.Produccion;
import com.daw.agrot.exceptions.RecursoNoEncontradoException;
import com.daw.agrot.repositories.ProduccionRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class ProduccionServiceImpl implements ProduccionService {

    private final ProduccionRepository produccionRepository;

    public ProduccionServiceImpl(ProduccionRepository produccionRepository) {
        this.produccionRepository = produccionRepository;
    }

    @Override
    public List<Produccion> getAllProducciones() {
        return produccionRepository.findAll();
    }

    @Override
    public List<Produccion> getAllProducciones(Long userId) {
        // Implementación para obtener todas las producciones de parcelas de un usuario específico
        return produccionRepository.findAllByParcelaUsuarioId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Produccion getProduccionById(Long id, Long userId) {
        Produccion produccion = produccionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producción con id " + id + " no encontrada"));
        if (produccion.getParcela() == null || produccion.getParcela().getUsuario() == null
                || userId == null || !Objects.equals(produccion.getParcela().getUsuario().getId(), userId)) {
            throw new AccessDeniedException("No tienes permiso para acceder a esta producción");
        }
        return produccion;
    }

    @Override
    public void saveProduccion(Produccion produccion) {
        produccionRepository.save(produccion);
    }

    @Override
    public void deleteProduccionById(Long id) {
        produccionRepository.deleteById(id);
    }
}
