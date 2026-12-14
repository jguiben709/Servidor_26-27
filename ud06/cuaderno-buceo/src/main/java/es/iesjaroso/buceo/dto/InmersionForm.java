package es.iesjaroso.buceo.dto;

import es.iesjaroso.buceo.modelo.Inmersion;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Objeto de formulario para alta y edición de inmersiones.
 * No usamos la entidad en el formulario: así el usuario no puede "colar"
 * campos como el propietario (ataque de asignación masiva).
 */
public class InmersionForm {

    @NotNull(message = "Indica la fecha de la inmersión")
    @PastOrPresent(message = "La fecha no puede ser futura")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotBlank(message = "Indica el punto de buceo")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String puntoBuceo;

    @NotNull(message = "Indica la profundidad máxima")
    @DecimalMin(value = "0.5", message = "Al menos 0,5 m")
    @DecimalMax(value = "60.0", message = "Más de 60 m queda fuera del buceo recreativo")
    private Double profundidadMaxima;

    @NotNull(message = "Indica la duración")
    @Min(value = 1, message = "Al menos 1 minuto")
    @Max(value = 240, message = "Máximo 240 minutos")
    private Integer duracionMinutos;

    @Size(max = 500, message = "Máximo 500 caracteres")
    private String notas;

    public InmersionForm() {
        this.fecha = LocalDate.now();
    }

    public static InmersionForm desde(Inmersion i) {
        var form = new InmersionForm();
        form.fecha = i.getFecha();
        form.puntoBuceo = i.getPuntoBuceo();
        form.profundidadMaxima = i.getProfundidadMaxima();
        form.duracionMinutos = i.getDuracionMinutos();
        form.notas = i.getNotas();
        return form;
    }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getPuntoBuceo() { return puntoBuceo; }
    public void setPuntoBuceo(String puntoBuceo) { this.puntoBuceo = puntoBuceo; }
    public Double getProfundidadMaxima() { return profundidadMaxima; }
    public void setProfundidadMaxima(Double profundidadMaxima) { this.profundidadMaxima = profundidadMaxima; }
    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) { this.duracionMinutos = duracionMinutos; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
