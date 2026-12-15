package cl.ufro.biblioteca.prestamos.controller;

import cl.ufro.biblioteca.prestamos.dto.SolicitudPrestamoRequest;
import cl.ufro.biblioteca.prestamos.dto.ValidacionResponse;
import cl.ufro.biblioteca.prestamos.service.PrestamoService;
import cl.ufro.biblioteca.prestamos.validator.ResultadoValidacion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Controlador REST para validar solicitudes de préstamo de libros.
 */
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @PostMapping("/validar")
    public ResponseEntity<ValidacionResponse> validar(
            @RequestBody(required = false) SolicitudPrestamoRequest request
    ) {
        String cadena = request != null ? request.cadena() : null;
        ResultadoValidacion resultado = prestamoService.validarSolicitud(cadena);
        String timestamp = Instant.now(prestamoService.obtenerClock())
                .truncatedTo(ChronoUnit.SECONDS)
                .toString();

        if (resultado.valido()) {
            return ResponseEntity.ok(ValidacionResponse.exitosa(resultado.mensaje(), timestamp));
        }

        ValidacionResponse respuestaError = ValidacionResponse.fallida(resultado.errores(), timestamp);
        if (resultado.errorCantidadCampos()) {
            return ResponseEntity.badRequest().body(respuestaError);
        }
        return ResponseEntity.ok(respuestaError);
    }
}
