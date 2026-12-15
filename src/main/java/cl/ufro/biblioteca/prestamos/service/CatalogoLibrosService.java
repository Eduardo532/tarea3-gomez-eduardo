package cl.ufro.biblioteca.prestamos.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Servicio encargado de cargar y exponer los códigos de libros desde el catálogo CSV.
 */
@Service
public class CatalogoLibrosService {

    private static final String RUTA_CATALOGO = "libros.csv";

    private final Set<String> codigos;

    @Autowired
    public CatalogoLibrosService() {
        this(new ClassPathResource(RUTA_CATALOGO));
    }

    public CatalogoLibrosService(Resource catalogoResource) {
        Objects.requireNonNull(catalogoResource, "catalogoResource no puede ser nulo");
        this.codigos = cargarCodigosDesdeCsv(catalogoResource);
    }

    public Set<String> obtenerCodigos() {
        return codigos;
    }

    private Set<String> cargarCodigosDesdeCsv(Resource resource) {
        Set<String> resultado = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            boolean primeraLinea = true;
            while ((linea = reader.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false;
                    continue;
                }
                String codigo = extraerCodigo(linea);
                if (!codigo.isEmpty()) {
                    resultado.add(codigo);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar el catálogo de libros desde " + resource.getDescription(), e);
        }
        return Set.copyOf(resultado);
    }

    private String extraerCodigo(String linea) {
        String limpia = linea.trim();
        if (limpia.isEmpty()) {
            return "";
        }
        int indiceComa = limpia.indexOf(',');
        return (indiceComa >= 0 ? limpia.substring(0, indiceComa) : limpia).trim();
    }
}
