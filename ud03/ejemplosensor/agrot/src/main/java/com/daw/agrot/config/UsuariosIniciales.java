package com.daw.agrot.config;

import com.daw.agrot.entities.Rol;
import com.daw.agrot.entities.Usuario;
import com.daw.agrot.repositories.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UsuariosIniciales implements CommandLineRunner {
    private String claveAdmin;
    private UsuarioRepository repositorio;
    private PasswordEncoder codificador;

    public UsuariosIniciales(UsuarioRepository repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    @Transactional
    @Override public void run(String... args) {
        repositorio.findByUsername("admin")
                .orElseGet(() -> {
                    Usuario admin = new Usuario("admin", codificador.encode("12345678"), "administrador", Rol.ADMIN);
                    return repositorio.save(admin);
                });

    }
}
