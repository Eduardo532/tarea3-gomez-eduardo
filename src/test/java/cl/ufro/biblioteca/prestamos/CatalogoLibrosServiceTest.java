package cl.ufro.biblioteca.prestamos;

import cl.ufro.biblioteca.prestamos.service.CatalogoLibrosService;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
