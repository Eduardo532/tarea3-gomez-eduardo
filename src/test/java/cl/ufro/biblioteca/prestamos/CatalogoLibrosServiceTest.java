package cl.ufro.biblioteca.prestamos;

import cl.ufro.biblioteca.prestamos.service.CatalogoLibrosService;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogoLibrosServiceTest {

    @Test
    void debeCargarTodosLosCodigosDesdeLibrosCsv() {
        CatalogoLibrosService service = new CatalogoLibrosService();
        Set<String> codigos = service.obtenerCodigos();

        assertEquals(6, codigos.size());
        assertTrue(codigos.contains("INF-0001"));
        assertTrue(codigos.contains("INF-0042"));
        assertTrue(codigos.contains("MAT-0107"));
        assertTrue(codigos.contains("FIS-0230"));
        assertTrue(codigos.contains("QUI-0015"));
        assertTrue(codigos.contains("HIS-0500"));
    }

    @Test
    void debeIgnorarLineasVaciasYParsearCodigosSinTitulo() {
        String csv = "codigo,titulo\n\n  INF-0001 , Intro\nMAT-0107\n";
        ByteArrayResource recurso = new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8));

        CatalogoLibrosService service = new CatalogoLibrosService(recurso);

        assertEquals(Set.of("INF-0001", "MAT-0107"), service.obtenerCodigos());
    }

    @Test
    void debeLanzarExcepcionSiElRecursoNoExiste() {
        ClassPathResource inexistente = new ClassPathResource("no-existe.csv");

        assertThrows(IllegalStateException.class, () -> new CatalogoLibrosService(inexistente));
    }
}
