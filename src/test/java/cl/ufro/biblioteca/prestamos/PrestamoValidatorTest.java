package cl.ufro.biblioteca.prestamos;

import cl.ufro.biblioteca.prestamos.validator.ErrorValidacion;
import cl.ufro.biblioteca.prestamos.validator.PrestamoValidator;
import cl.ufro.biblioteca.prestamos.validator.ResultadoValidacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrestamoValidatorTest {

    private static final Set<String> CATALOGO = Set.of(
            "INF-0001", "INF-0042", "MAT-0107", "FIS-0230", "QUI-0015", "HIS-0500"
    );

    private static final Clock CLOCK_FIJO = Clock.fixed(
            Instant.parse("2026-12-15T12:00:00Z"),
            ZoneOffset.UTC
    );

    private PrestamoValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PrestamoValidator(CATALOGO, CLOCK_FIJO);
    }

    // --- Regla general de cadena ---

    @Test
    void cadenaConMenosDeCincoCamposDebeRetornarErrorCadena() {
        ResultadoValidacion resultado = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10");

        assertFalse(resultado.valido());
        assertTrue(resultado.errorCantidadCampos());
        assertEquals(
                List.of(new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos")),
                resultado.errores()
        );
    }

    @Test
    void cadenaNulaDebeRetornarErrorCadena() {
        ResultadoValidacion resultado = validator.validar(null);

        assertFalse(resultado.valido());
        assertTrue(resultado.errorCantidadCampos());
        assertEquals(
                List.of(new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos")),
                resultado.errores()
        );
    }

    // --- Regla 1: codigo_libro ---

    @Test
    void codigoLibroValidoYEnCatalogoDebeSerValido() {
        ResultadoValidacion resultado = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertTrue(resultado.valido());
        assertEquals("Préstamo validado correctamente", resultado.mensaje());
        assertTrue(resultado.errores().isEmpty());
    }

    @Test
    void codigoLibroConFormatoInvalidoDebeReportarErrorFormato() {
        ResultadoValidacion resultado = validator.validar("inf-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("codigo_libro", "Formato de código no válido")),
                resultado.errores()
        );
    }

    @Test
    void codigoLibroNoExistenteEnCatalogoDebeReportarNoEncontrado() {
        ResultadoValidacion resultado = validator.validar("INF-9999,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo")),
                resultado.errores()
        );
    }

    // --- Regla 2: rut_usuario ---

    @Test
    void rutUsuarioConDigitoKMayusculaDebeSerValido() {
        ResultadoValidacion resultado = validator.validar("MAT-0107,18.000.002-K,funcionario,2026-12-01,2026-12-11");

        assertTrue(resultado.valido());
    }

    @Test
    void rutUsuarioConFormatoInvalidoDebeReportarErrorFormato() {
        ResultadoValidacion resultado = validator.validar("MAT-0107,20345678-6,funcionario,2026-12-01,2026-12-11");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("rut_usuario", "Formato de RUT no válido")),
                resultado.errores()
        );
    }

    @Test
    void rutUsuarioConDigitoVerificadorIncorrectoDebeReportarErrorDv() {
        ResultadoValidacion resultado = validator.validar("FIS-0230,20.345.678-9,funcionario,2026-11-10,2026-11-15");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto")),
                resultado.errores()
        );
    }

    // --- Regla 3: tipo_usuario ---

    @Test
    void tipoUsuarioDocenteValidoDebeAceptarHastaCatorceDias() {
        ResultadoValidacion resultado = validator.validar("HIS-0500,19.876.543-0,docente,2026-12-01,2026-12-15");

        assertTrue(resultado.valido());
    }

    @Test
    void tipoUsuarioNoValidoDebeReportarErrorTipoUsuario() {
        ResultadoValidacion resultado = validator.validar("HIS-0500,19.876.543-0,egresado,2026-12-01,2026-12-10");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido")),
                resultado.errores()
        );
    }

    // --- Regla 4: fecha_prestamo ---

    @Test
    void fechaPrestamoIgualAHoyDebeSerValida() {
        ResultadoValidacion resultado = validator.validar("INF-0001,12.345.678-5,estudiante,2026-12-15,2026-12-20");

        assertTrue(resultado.valido());
    }

    @Test
    void fechaPrestamoInexistenteEnCalendarioDebeReportarErrorFormato() {
        ResultadoValidacion resultado = validator.validar("INF-0001,12.345.678-5,estudiante,2026-02-30,2026-03-05");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido")),
                resultado.errores()
        );
    }

    @Test
    void fechaPrestamoPosteriorAHoyDebeReportarErrorFechaPosterior() {
        ResultadoValidacion resultado = validator.validar("INF-0001,12.345.678-5,estudiante,2026-12-16,2026-12-20");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual")),
                resultado.errores()
        );
    }

    // --- Regla 5: fecha_devolucion ---

    @Test
    void fechaDevolucionConFormatoInvalidoDebeReportarErrorFormato() {
        ResultadoValidacion resultado = validator.validar("QUI-0015,12.345.678-5,estudiante,2026-12-01,2026-99-99");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("fecha_devolucion", "Formato de fecha no válido")),
                resultado.errores()
        );
    }

    @Test
    void fechaDevolucionIgualAPrestamoDebeReportarErrorPosterior() {
        ResultadoValidacion resultado = validator.validar("QUI-0015,12.345.678-5,estudiante,2026-12-01,2026-12-01");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo")),
                resultado.errores()
        );
    }

    @Test
    void fechaDevolucionQueSuperaPlazoDeEstudianteDebeReportarPlazoExcedido() {
        ResultadoValidacion resultado = validator.validar("QUI-0015,12.345.678-5,estudiante,2026-12-01,2026-12-10");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")),
                resultado.errores()
        );
    }

    @Test
    void siTipoUsuarioEsInvalidoSoloValidaFormatoDeFechaDevolucion() {
        ResultadoValidacion resultado = validator.validar("QUI-0015,12.345.678-5,invitado,2026-12-10,2026-12-01");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido")),
                resultado.errores()
        );
    }

    @Test
    void siFechaPrestamoEsInvalidaSoloValidaFormatoDeFechaDevolucion() {
        ResultadoValidacion resultado = validator.validar("QUI-0015,12.345.678-5,estudiante,2026-12-20,2026-12-01");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual")),
                resultado.errores()
        );
    }

    @Test
    void cadenaConMasDeCincoCamposDebeRetornarErrorCadena() {
        ResultadoValidacion resultado = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,extra");

        assertFalse(resultado.valido());
        assertTrue(resultado.errorCantidadCampos());
        assertEquals(
                List.of(new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos")),
                resultado.errores()
        );
    }

    @Test
    void funcionarioConPlazoMayorADiezDiasDebeReportarPlazoExcedido() {
        ResultadoValidacion resultado = validator.validar("MAT-0107,18.000.002-K,funcionario,2026-12-01,2026-12-12");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")),
                resultado.errores()
        );
    }

    @Test
    void docenteConPlazoMayorACatorceDiasDebeReportarPlazoExcedido() {
        ResultadoValidacion resultado = validator.validar("HIS-0500,19.876.543-0,docente,2026-12-01,2026-12-16");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(new ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")),
                resultado.errores()
        );
    }

    @Test
    void constructorConRelojPorDefectoDebeValidarCorrectamente() {
        PrestamoValidator validatorPorDefecto = new PrestamoValidator(CATALOGO);
        ResultadoValidacion resultado = validatorPorDefecto.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertTrue(resultado.valido());
    }

    @Test
    void multiplesErroresDebenReportarseEnOrdenDeLaCadena() {
        ResultadoValidacion resultado = validator.validar("INF-9999,20.345.678-9,estudiante,2026-12-01,2026-12-20");

        assertFalse(resultado.valido());
        assertEquals(
                List.of(
                        new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"),
                        new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"),
                        new ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")
                ),
                resultado.errores()
        );
    }
}
