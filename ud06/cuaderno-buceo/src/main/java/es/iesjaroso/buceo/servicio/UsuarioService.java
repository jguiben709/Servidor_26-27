package es.iesjaroso.buceo.servicio;

import es.iesjaroso.buceo.modelo.Rol;
import es.iesjaroso.buceo.modelo.Usuario;
import es.iesjaroso.buceo.repositorio.ResumenUsuario;
import es.iesjaroso.buceo.repositorio.UsuarioRepository;
import es.iesjaroso.buceo.dto.RegistroForm;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public boolean existe(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    /**
     * Da de alta un usuario normal. El rol nunca viene del formulario:
     * si viniera, cualquiera podría registrarse como ADMIN.
     */
    public Usuario registrar(RegistroForm form) {
        String hash = passwordEncoder.encode(form.getPassword());
        var usuario = new Usuario(form.getUsername().trim(), hash, form.getNombre().trim(), Rol.USER);
        return usuarioRepository.save(usuario);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<ResumenUsuario> resumen() {
        return usuarioRepository.resumenPorUsuario();
    }
}
