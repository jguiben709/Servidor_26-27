package com.daw.agrot.services;

import com.daw.agrot.entities.*;
import com.daw.agrot.exceptions.RecursoNoEncontradoException;
import com.daw.agrot.repositories.ParcelaRepository;
import com.daw.agrot.repositories.ParcelaTrabajadorRepository;
import com.daw.agrot.repositories.TrabajadorRepository;
import com.daw.agrot.repositories.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParcelaServiceImpl implements ParcelaService {

    private static final Logger logger = LoggerFactory.getLogger(ParcelaServiceImpl.class);

    private final ParcelaRepository parcelaRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final ParcelaTrabajadorRepository parcelaTrabajadorRepository;
    private final UsuarioRepository usuarioRepository;

    public ParcelaServiceImpl(ParcelaRepository parcelaRepository, TrabajadorRepository trabajadorRepository, ParcelaTrabajadorRepository parcelaTrabajadorRepository, UsuarioRepository usuarioRepository) {
        this.parcelaRepository = parcelaRepository;
        this.trabajadorRepository = trabajadorRepository;
        this.parcelaTrabajadorRepository = parcelaTrabajadorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    //Comprobar si el usuario autenticado es propietario de la parcela
    public boolean esPropietario(Long parcelaId, Authentication auth) {
        return parcelaRepository.existsByIdAndUsuarioUsername(parcelaId, auth.getName());
    }

    @Override
    public List<Parcela> getAllParcels() {
        return parcelaRepository.findAll();
    }

    @Override
    public List<Parcela> getAllParcels(Long userId) {
        return parcelaRepository.findAllByUsuarioId(userId);
    }

    @Override
    public List<Parcela> getAllParcelsByNameAndTipo(String name, String tipo, Long userId) {
        if (tipo.equals("TODOS")) {
            return parcelaRepository.findAllByNameContainingIgnoreCaseAndUsuarioId(name, userId);
        } else {
            return parcelaRepository.findAllByNameContainingIgnoreCaseAndTipoEqualsAndUsuarioId(name, TipoCultivo.valueOf(tipo), userId);
        }
    }

    @Override
    @PreAuthorize("@parcelaServiceImpl.esPropietario(#id, authentication)")
    public Parcela getParcelById(Long id) {
        return parcelaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Parcela con id " +
                                id + " no encontrada"));
    }

    @Transactional
    @Override
    public void saveParcel(Parcela parcela, Long userId) {
        // Obtenemos el usuario por su ID y lanzamos una excepción si no se encuentra
        Usuario usuario = usuarioRepository.findById(userId).orElseThrow(() ->
                new RecursoNoEncontradoException("Usuario con id " +
                        userId + " no encontrado"));

        //A la parcela le asignamos el usuario y añadimos la parcela a la lista de parcelas del usuario
        parcela.setUsuario(usuario);
        usuario.anadirParcela(parcela);

        parcelaRepository.save(parcela);
    }

    @Override
    @PreAuthorize("@parcelaServiceImpl.esPropietario(#id, authentication)")
    public void deleteParcelById(Long id) {
        parcelaRepository.deleteById(id);
    }

    @Override
    public double superficieTotal() {
        return parcelaRepository.findAll().stream()
                .mapToDouble(Parcela::getSuperficie)
                .sum();
    }

    @Override
    public void asignarTrabajadorToParcela(Long id, Long trabajadorId, String fechaInicio) {
        Parcela parcela = getParcelById(id);
        Trabajador trabajador = trabajadorRepository.findById(trabajadorId).get();

        ParcelaTrabajador pt = new ParcelaTrabajador();
        pt.setParcela(parcela);
        pt.setTrabajador(trabajador);
        pt.setFechaInicio(java.time.LocalDate.parse(fechaInicio));

        parcelaTrabajadorRepository.save(pt);

    }
}
