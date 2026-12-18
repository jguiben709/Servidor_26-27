package com.daw.agrot.repositories;

import com.daw.agrot.entities.Produccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProduccionRepository extends JpaRepository<Produccion, Long> {
    public List<Produccion> findAllByParcelaUsuarioId(Long userId);
}
