package cl.ufro.biblioteca.prestamos.validator;

/**
 * Representa un error de validación asociado a un campo específico de la solicitud.
 */
public record ErrorValidacion(String campo, String mensaje) {
}
