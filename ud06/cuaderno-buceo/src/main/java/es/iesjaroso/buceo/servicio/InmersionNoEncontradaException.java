package es.iesjaroso.buceo.servicio;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Se lanza tanto si la inmersión no existe como si existe pero es de otro usuario.
 * Responder 404 en ambos casos evita confirmar a un curioso que ese id existe.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class InmersionNoEncontradaException extends RuntimeException {

    public InmersionNoEncontradaException(Long id) {
        super("No existe la inmersión " + id + " en tu cuaderno");
    }
}
