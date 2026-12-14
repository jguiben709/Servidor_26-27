package es.iesjaroso.buceo.repositorio;

import es.iesjaroso.buceo.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** La usa el UserDetailsService para buscar al usuario que intenta entrar. */
    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    /** Resumen para el panel de administración: cada usuario con su número de inmersiones. */
    @Query("""
            select new es.iesjaroso.buceo.repositorio.ResumenUsuario(
                   u.username, u.nombre, u.rol, u.fechaAlta, count(i))
            from Usuario u left join u.inmersiones i
            group by u.id, u.username, u.nombre, u.rol, u.fechaAlta
            order by u.username
            """)
    List<ResumenUsuario> resumenPorUsuario();
}
