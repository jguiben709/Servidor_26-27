package es.iesjaroso.buceo.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Usuario que inicia sesión en la aplicación. Cada usuario tiene su propio
 * cuaderno de inmersiones (relación 1:N).
 */
@Entity
@Table(name = "usuarios")
@NoArgsConstructor
@Getter
@Setter
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String username;

    /** Hash BCrypt de la contraseña: nunca la contraseña en claro. */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Rol rol = Rol.USER;

    @Column(nullable = false)
    private LocalDateTime fechaAlta = LocalDateTime.now();

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Inmersion> inmersiones = new ArrayList<>();

    public Usuario(String username, String password, String nombre, Rol rol) {
        this.username = username;
        this.password = password;
        this.nombre = nombre;
        this.rol = rol;
    }

    /** Mantiene sincronizados los dos lados de la relación. */
    public void anadirInmersion(Inmersion inmersion) {
        inmersiones.add(inmersion);
        inmersion.setUsuario(this);
    }

}
