package com.daw.agrot.repositories;

import com.daw.agrot.entities.Lectura;
import com.daw.agrot.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);
    boolean existsByUsername(String username);


}
