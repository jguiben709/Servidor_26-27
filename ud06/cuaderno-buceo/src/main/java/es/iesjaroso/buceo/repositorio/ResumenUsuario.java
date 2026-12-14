package es.iesjaroso.buceo.repositorio;

import es.iesjaroso.buceo.modelo.Rol;

import java.time.LocalDateTime;

/** Proyección de solo lectura para el panel de administración. */
public record ResumenUsuario(String username, String nombre, Rol rol,
                             LocalDateTime fechaAlta, Long numInmersiones) {
}
