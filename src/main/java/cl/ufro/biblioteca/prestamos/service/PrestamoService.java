package cl.ufro.biblioteca.prestamos.service;

import cl.ufro.biblioteca.prestamos.validator.PrestamoValidator;
import cl.ufro.biblioteca.prestamos.validator.ResultadoValidacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Servicio de aplicación que coordina la validación de solicitudes de préstamo.
 */
@Service
public class PrestamoService {

    private final PrestamoValidator validator;
    private final Clock clock;

    @Autowired
    public PrestamoService(CatalogoLibrosService catalogoLibrosService) {
        this(catalogoLibrosService, Clock.systemDefaultZone());
    }

    public PrestamoService(CatalogoLibrosService catalogoLibrosService, Clock clock) {
        this.clock = clock;
        this.validator = new PrestamoValidator(catalogoLibrosService.obtenerCodigos(), clock);
    }

    public ResultadoValidacion validarSolicitud(String cadena) {
        return validator.validar(cadena);
    }

    public Clock obtenerClock() {
        return clock;
    }
}
