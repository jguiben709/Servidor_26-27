package es.iesjaroso.buceo.modelo;

/**
 * Roles de la aplicación. Spring Security les antepone "ROLE_" al convertirlos
 * en autoridades: Rol.ADMIN -> "ROLE_ADMIN", que es lo que comprueba hasRole('ADMIN').
 */
public enum Rol {
    USER,
    ADMIN
}
