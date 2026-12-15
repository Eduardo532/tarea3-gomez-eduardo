package cl.ufro.biblioteca.prestamos.validator;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validador de solicitudes de préstamo de libros.
 */
public class PrestamoValidator {

    private static final Pattern CODIGO_PATTERN = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Pattern RUT_PATTERN = Pattern.compile("^\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]$");
    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    private final Set<String> codigosLibros;
    private final Clock clock;

    public PrestamoValidator(Set<String> codigosLibros, Clock clock) {
        this.codigosLibros = codigosLibros;
        this.clock = clock;
    }

    public ResultadoValidacion validar(String cadena) {
        if (cadena == null) {
            return ResultadoValidacion.errorCadena("La cadena debe contener exactamente 5 campos");
        }
        String[] campos = cadena.split(",", -1);
        if (campos.length != 5) {
            return ResultadoValidacion.errorCadena("La cadena debe contener exactamente 5 campos");
        }

        List<ErrorValidacion> errores = new ArrayList<>();

        String codigoLibro = campos[0];
        if (!CODIGO_PATTERN.matcher(codigoLibro).matches()) {
            errores.add(new ErrorValidacion("codigo_libro", "Formato de código no válido"));
        } else if (!codigosLibros.contains(codigoLibro)) {
            errores.add(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }

        String rutUsuario = campos[1];
        if (!RUT_PATTERN.matcher(rutUsuario).matches()) {
            errores.add(new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
        } else if (!esRutValido(rutUsuario)) {
            errores.add(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }

        String tipoUsuario = campos[2];
        boolean tipoUsuarioValido = "estudiante".equals(tipoUsuario)
                || "docente".equals(tipoUsuario)
                || "funcionario".equals(tipoUsuario);
        if (!tipoUsuarioValido) {
            errores.add(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
        }

        LocalDate fechaPrestamo = null;
        boolean fechaPrestamoValida = false;
        try {
            fechaPrestamo = LocalDate.parse(campos[3], FECHA_FORMATTER);
            if (fechaPrestamo.isAfter(LocalDate.now(clock))) {
                errores.add(new ErrorValidacion("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual"));
            } else {
                fechaPrestamoValida = true;
            }
        } catch (DateTimeParseException e) {
            errores.add(new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"));
        }

        try {
            LocalDate fechaDevolucion = LocalDate.parse(campos[4], FECHA_FORMATTER);
            if (fechaPrestamoValida && tipoUsuarioValido) {
                if (!fechaDevolucion.isAfter(fechaPrestamo)) {
                    errores.add(new ErrorValidacion("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"));
                } else {
                    int maxDias = "estudiante".equals(tipoUsuario) ? 7 : ("funcionario".equals(tipoUsuario) ? 10 : 14);
                    long dias = ChronoUnit.DAYS.between(fechaPrestamo, fechaDevolucion);
                    if (dias > maxDias) {
                        errores.add(new ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario"));
                    }
                }
            }
        } catch (DateTimeParseException e) {
            errores.add(new ErrorValidacion("fecha_devolucion", "Formato de fecha no válido"));
        }

        if (errores.isEmpty()) {
            return ResultadoValidacion.exitoso();
        }
        return ResultadoValidacion.conErrores(errores);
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
        char dvCalculado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        return dvIngresado == dvCalculado;
    }
}
