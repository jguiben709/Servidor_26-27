package com.daw.agrot.services;

import com.daw.agrot.dto.RegistroForm;
import com.daw.agrot.entities.Usuario;

public class UsuarioServiceImpl implements UsuarioService {
    @Override
    public boolean existe(String username) {
        return false;
    }

    @Override
    public Usuario registrar(RegistroForm form) {
        return null;
    }
}
