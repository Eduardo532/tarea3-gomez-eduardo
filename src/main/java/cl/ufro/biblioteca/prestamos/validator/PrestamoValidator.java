package cl.ufro.biblioteca.prestamos.validator;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validador de solicitudes de préstamo de libros para la Biblioteca Central UFRO.
 */
public class PrestamoValidator {

    private static final int CANTIDAD_CAMPOS_ESPERADA = 5;
    private static final Pattern CODIGO_PATTERN = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Pattern RUT_PATTERN = Pattern.compile("^\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]$");
    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final Map<String, Integer> PLAZOS_MAXIMOS_POR_TIPO = Map.of(
            "estudiante", 7,
            "funcionario", 10,
            "docente", 14
    );
    private static final String MSG_FORMATO_FECHA_NO_VALIDO = "Formato de fecha no válido";

    private final Set<String> codigosLibros;
    private final Clock clock;

    public PrestamoValidator(Set<String> codigosLibros) {
        this(codigosLibros, Clock.systemDefaultZone());
    }

    public PrestamoValidator(Set<String> codigosLibros, Clock clock) {
        this.codigosLibros = Set.copyOf(Objects.requireNonNull(codigosLibros, "codigosLibros no puede ser nulo"));
        this.clock = Objects.requireNonNull(clock, "clock no puede ser nulo");
    }

    /**
     * Valida una cadena de solicitud con 5 campos separados por coma.
     */
    public ResultadoValidacion validar(String cadena) {
        if (cadena == null) {
            return ResultadoValidacion.errorCadena("La cadena debe contener exactamente 5 campos");
        }
        String[] campos = cadena.split(",", -1);
        if (campos.length != CANTIDAD_CAMPOS_ESPERADA) {
            return ResultadoValidacion.errorCadena("La cadena debe contener exactamente 5 campos");
        }

        List<ErrorValidacion> errores = new ArrayList<>();

        validarCodigoLibro(campos[0], errores);
        validarRutUsuario(campos[1], errores);
        boolean tipoUsuarioValido = validarTipoUsuario(campos[2], errores);
        Optional<LocalDate> fechaPrestamo = validarFechaPrestamo(campos[3], errores);
        validarFechaDevolucion(campos[4], fechaPrestamo.orElse(null), tipoUsuarioValido ? campos[2] : null, errores);

        return errores.isEmpty()
                ? ResultadoValidacion.exitoso()
                : ResultadoValidacion.conErrores(errores);
    }

    private void validarCodigoLibro(String codigoLibro, List<ErrorValidacion> errores) {
        if (!CODIGO_PATTERN.matcher(codigoLibro).matches()) {
            errores.add(new ErrorValidacion("codigo_libro", "Formato de código no válido"));
            return;
        }
        if (!codigosLibros.contains(codigoLibro)) {
            errores.add(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }
    }

    private void validarRutUsuario(String rutUsuario, List<ErrorValidacion> errores) {
        if (!RUT_PATTERN.matcher(rutUsuario).matches()) {
            errores.add(new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
            return;
        }
        if (!esRutValido(rutUsuario)) {
            errores.add(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }
    }

    private boolean validarTipoUsuario(String tipoUsuario, List<ErrorValidacion> errores) {
        if (!PLAZOS_MAXIMOS_POR_TIPO.containsKey(tipoUsuario)) {
            errores.add(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
            return false;
        }
        return true;
    }

    private Optional<LocalDate> validarFechaPrestamo(String textoFecha, List<ErrorValidacion> errores) {
        Optional<LocalDate> fecha = parsearFecha(textoFecha);
        if (fecha.isEmpty()) {
            errores.add(new ErrorValidacion("fecha_prestamo", MSG_FORMATO_FECHA_NO_VALIDO));
            return Optional.empty();
        }
        if (fecha.get().isAfter(LocalDate.now(clock))) {
            errores.add(new ErrorValidacion("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual"));
            return Optional.empty();
        }
        return fecha;
    }

    private void validarFechaDevolucion(
            String textoFecha,
            LocalDate fechaPrestamo,
            String tipoUsuarioValido,
            List<ErrorValidacion> errores
    ) {
        Optional<LocalDate> fechaDevolucion = parsearFecha(textoFecha);
        if (fechaDevolucion.isEmpty()) {
            errores.add(new ErrorValidacion("fecha_devolucion", MSG_FORMATO_FECHA_NO_VALIDO));
            return;
        }
        if (fechaPrestamo == null || tipoUsuarioValido == null) {
            return;
        }
        LocalDate devolucion = fechaDevolucion.get();
        if (!devolucion.isAfter(fechaPrestamo)) {
            errores.add(new ErrorValidacion("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"));
            return;
        }
        int maxDias = PLAZOS_MAXIMOS_POR_TIPO.get(tipoUsuarioValido);
        long dias = ChronoUnit.DAYS.between(fechaPrestamo, devolucion);
        if (dias > maxDias) {
            errores.add(new ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario"));
        }
    }

    private Optional<LocalDate> parsearFecha(String textoFecha) {
        try {
            return Optional.of(LocalDate.parse(textoFecha, FECHA_FORMATTER));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    private boolean esRutValido(String rut) {
        String[] partes = rut.split("-");
        String cuerpo = partes[0].replace(".", "");
        char dvIngresado = partes[1].charAt(0);

        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }

        int resto = 11 - (suma % 11);
        char dvCalculado = switch (resto) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> (char) ('0' + resto);
        };
        return dvIngresado == dvCalculado;
    }
}
