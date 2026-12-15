package cl.ufro.biblioteca.prestamos.validator;

import java.util.List;

/**
 * Resultado de validar una cadena de solicitud de préstamo.
 */
public record ResultadoValidacion(
        boolean valido,
        String mensaje,
        List<ErrorValidacion> errores,
        boolean errorCantidadCampos
) {

    public static ResultadoValidacion exitoso() {
        return new ResultadoValidacion(true, "Préstamo validado correctamente", List.of(), false);
    }

    public static ResultadoValidacion conErrores(List<ErrorValidacion> errores) {
        return new ResultadoValidacion(false, null, List.copyOf(errores), false);
    }

    public static ResultadoValidacion errorCadena(String mensaje) {
        return new ResultadoValidacion(
                false,
                null,
                List.of(new ErrorValidacion("cadena", mensaje)),
                true
        );
    }
}
