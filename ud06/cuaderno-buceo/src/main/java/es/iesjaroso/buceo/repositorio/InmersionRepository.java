package es.iesjaroso.buceo.repositorio;

import es.iesjaroso.buceo.modelo.Inmersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InmersionRepository extends JpaRepository<Inmersion, Long> {

    /** Solo las inmersiones del usuario autenticado, de la más reciente a la más antigua. */
    List<Inmersion> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    /**
     * Busca por id Y propietario. Si el id existe pero es de otro usuario,
     * devuelve vacío: así nadie puede ver una inmersión ajena cambiando el id de la URL.
     */
    Optional<Inmersion> findByIdAndUsuarioId(Long id, Long usuarioId);

    /** Para el panel de administración: todas, con su propietario ya cargado (evita N+1). */
    @Query("select i from Inmersion i join fetch i.usuario order by i.fecha desc")
    List<Inmersion> findAllConUsuario();
}
