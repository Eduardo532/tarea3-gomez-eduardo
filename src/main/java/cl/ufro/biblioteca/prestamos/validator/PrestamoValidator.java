package cl.ufro.biblioteca.prestamos.validator;

import java.time.Clock;
import java.util.Set;

/**
 * Validador de solicitudes de préstamo de libros.
 */
public class PrestamoValidator {

    private final Set<String> codigosLibros;
    private final Clock clock;

    public PrestamoValidator(Set<String> codigosLibros, Clock clock) {
        this.codigosLibros = codigosLibros;
        this.clock = clock;
    }

    public ResultadoValidacion validar(String cadena) {
        throw new UnsupportedOperationException("Pendiente de implementación (TDD Rojo)");
    }
}
