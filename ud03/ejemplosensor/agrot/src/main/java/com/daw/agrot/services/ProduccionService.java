package com.daw.agrot.services;

import com.daw.agrot.entities.Produccion;

import java.util.List;

public interface ProduccionService {
    List<Produccion> getAllProducciones();
    List<Produccion> getAllProducciones(Long userId);
    Produccion getProduccionById(Long id, Long userId);
    void saveProduccion(Produccion produccion);
    void deleteProduccionById(Long id);
}
