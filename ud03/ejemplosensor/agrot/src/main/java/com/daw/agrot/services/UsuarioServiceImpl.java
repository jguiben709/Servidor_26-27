package com.daw.agrot.services;

import com.daw.agrot.dto.RegistroForm;
import com.daw.agrot.entities.Rol;
import com.daw.agrot.entities.Usuario;
import com.daw.agrot.repositories.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    public boolean existe(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    @Override
    public Usuario registrar(RegistroForm form) {
        String hash = passwordEncoder.encode(form.getPassword());
        var usuario = new Usuario(form.getUsername().trim(), hash, form.getNombre().trim(), Rol.USER);
        return usuarioRepository.save(usuario);
    }
}
