package com.daw.agrot.services;

import com.daw.agrot.entities.Parcela;
import com.daw.agrot.entities.Sensor;

import java.util.List;

public interface ParcelaService {

    List<Parcela> getAllParcels();
    List<Parcela> getAllParcels(Long userId);
    List<Parcela> getAllParcelsByNameAndTipo(String name, String tipo, Long userId);
    Parcela getParcelById(Long id);
    void saveParcel(Parcela parcela, Long userId);
    void deleteParcelById(Long id);
    double superficieTotal();
    void asignarTrabajadorToParcela(Long id, Long trabajadorId, String fechaInicio);
}
