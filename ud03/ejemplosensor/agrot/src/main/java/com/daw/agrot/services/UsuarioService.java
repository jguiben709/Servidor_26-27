package com.daw.agrot.services;

import com.daw.agrot.dto.RegistroForm;
import com.daw.agrot.entities.Usuario;

public interface UsuarioService {

    public boolean existe(String username);
    public Usuario registrar(RegistroForm form);

}
