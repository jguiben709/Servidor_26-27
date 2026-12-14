package es.iesjaroso.buceo.servicio;

import es.iesjaroso.buceo.modelo.Inmersion;
import es.iesjaroso.buceo.modelo.Usuario;
import es.iesjaroso.buceo.repositorio.InmersionRepository;
import es.iesjaroso.buceo.repositorio.UsuarioRepository;
import es.iesjaroso.buceo.dto.InmersionForm;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lógica de negocio de las inmersiones.
 *
 * Todos los métodos reciben el id del usuario autenticado y filtran por él.
 * Es la capa de servicio, y no la vista, la que garantiza que cada uno
 * solo ve y toca lo suyo.
 */
@Service
@Transactional
public class InmersionService {

    private final InmersionRepository inmersionRepository;
    private final UsuarioRepository usuarioRepository;

    public InmersionService(InmersionRepository inmersionRepository, UsuarioRepository usuarioRepository) {
        this.inmersionRepository = inmersionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Inmersion> delUsuario(Long usuarioId) {
        return inmersionRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public Inmersion buscar(Long id, Long usuarioId) {
        return inmersionRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new InmersionNoEncontradaException(id));
    }

    public Inmersion crear(InmersionForm form, Long usuarioId) {
        Usuario usuario = usuarioRepository.getReferenceById(usuarioId);
        var inmersion = new Inmersion(form.getFecha(), form.getPuntoBuceo().trim(),
                form.getProfundidadMaxima(), form.getDuracionMinutos(), form.getNotas());
        usuario.anadirInmersion(inmersion);
        return inmersionRepository.save(inmersion);
    }

    public Inmersion actualizar(Long id, InmersionForm form, Long usuarioId) {
        Inmersion inmersion = buscar(id, usuarioId);   // si no es suya -> 404
        inmersion.setFecha(form.getFecha());
        inmersion.setPuntoBuceo(form.getPuntoBuceo().trim());
        inmersion.setProfundidadMaxima(form.getProfundidadMaxima());
        inmersion.setDuracionMinutos(form.getDuracionMinutos());
        inmersion.setNotas(form.getNotas());
        return inmersion;  // la entidad está gestionada: el cambio se guarda al cerrar la transacción
    }

    public void borrar(Long id, Long usuarioId) {
        Inmersion inmersion = buscar(id, usuarioId);
        inmersionRepository.delete(inmersion);
    }

    /** Segunda barrera, además de la regla /admin/** de SecurityConfig: autorización por método. */
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<Inmersion> todas() {
        return inmersionRepository.findAllConUsuario();
    }
}
