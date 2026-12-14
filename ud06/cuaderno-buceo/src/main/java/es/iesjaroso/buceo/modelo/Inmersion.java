package es.iesjaroso.buceo.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Una inmersión anotada en el cuaderno de un usuario.
 */
@Entity
@Table(name = "inmersiones")
@NoArgsConstructor
@Getter
@Setter
public class Inmersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 80)
    private String puntoBuceo;

    /** Profundidad máxima alcanzada, en metros. */
    @Column(nullable = false)
    private Double profundidadMaxima;

    /** Tiempo total bajo el agua, en minutos. */
    @Column(nullable = false)
    private Integer duracionMinutos;

    @Column(length = 500)
    private String notas;

    /** Propietario de la inmersión: es la clave para filtrar "lo mío". */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public Inmersion(LocalDate fecha, String puntoBuceo, Double profundidadMaxima,
                     Integer duracionMinutos, String notas) {
        this.fecha = fecha;
        this.puntoBuceo = puntoBuceo;
        this.profundidadMaxima = profundidadMaxima;
        this.duracionMinutos = duracionMinutos;
        this.notas = notas;
    }

}
