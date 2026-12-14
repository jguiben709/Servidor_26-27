package es.iesjaroso.buceo.web;

import es.iesjaroso.buceo.modelo.Inmersion;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Bean con ámbito de SESIÓN: Spring crea una instancia por cada sesión HTTP
 * (es decir, por cada navegador conectado) y la guarda como atributo de la HttpSession.
 *
 * Guarda las últimas inmersiones que ha consultado el usuario. Como vive en la sesión,
 * se conserva al navegar entre páginas y desaparece al cerrar sesión (logout invalida
 * la sesión) o cuando la sesión caduca (server.servlet.session.timeout).
 *
 * Es Serializable porque el contenedor puede necesitar persistir o replicar la sesión.
 * Solo guardamos datos pequeños y planos, nunca entidades JPA.
 */
@Component
@SessionScope
public class VistasRecientes implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final int MAXIMO = 5;

    /** Dato mínimo de cada inmersión visitada. */
    public record Vista(Long id, String puntoBuceo, LocalDate fecha) implements Serializable { }

    private final LinkedList<Vista> vistas = new LinkedList<>();

    /**
     * Usuario al que pertenece la lista. La sesión es del navegador, no del usuario:
     * si en el mismo navegador entra otra persona sin cerrar sesión antes, empezamos de cero.
     */
    private String propietario;

    public synchronized void registrar(String username, Inmersion inmersion) {
        comprobarPropietario(username);
        vistas.removeIf(v -> v.id().equals(inmersion.getId()));
        vistas.addFirst(new Vista(inmersion.getId(), inmersion.getPuntoBuceo(), inmersion.getFecha()));
        while (vistas.size() > MAXIMO) {
            vistas.removeLast();
        }
    }

    public synchronized void quitar(Long id) {
        vistas.removeIf(v -> v.id().equals(id));
    }

    public synchronized List<Vista> de(String username) {
        if (username == null || !username.equals(propietario)) {
            return Collections.emptyList();
        }
        return new ArrayList<>(vistas);
    }

    private void comprobarPropietario(String username) {
        if (!username.equals(propietario)) {
            vistas.clear();
            propietario = username;
        }
    }
}
