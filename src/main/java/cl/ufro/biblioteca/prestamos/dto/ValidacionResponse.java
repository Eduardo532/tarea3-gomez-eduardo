package cl.ufro.biblioteca.prestamos.dto;

import cl.ufro.biblioteca.prestamos.validator.ErrorValidacion;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Respuesta JSON del endpoint de validación de préstamos.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidacionResponse(
        boolean valido,
        String mensaje,
        List<ErrorValidacion> errores,
        String timestamp
) {

    public static ValidacionResponse exitosa(String mensaje, String timestamp) {
        return new ValidacionResponse(true, mensaje, null, timestamp);
    }

    public static ValidacionResponse fallida(List<ErrorValidacion> errores, String timestamp) {
        return new ValidacionResponse(false, null, errores, timestamp);
    }
}
