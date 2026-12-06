package trabalhoPratico.sistemaHospitalar.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ConsultasTest {

    private static final List<String> PALAVRAS = List.of("bb", "a", "cc", "ddd");

    @Test
    void filtraPeloPredicadoRecebido() {
        assertEquals(List.of("bb", "cc", "ddd"), Consultas.filtrar(PALAVRAS, texto -> texto.length() > 1));
    }

    @Test
    void ordenaPeloComparatorRecebido() {
        List<String> ordenadas = Consultas.ordenar(PALAVRAS, Comparator.comparing(String::length).reversed());

        assertEquals("ddd", ordenadas.getFirst());
        assertEquals("a", ordenadas.getLast());
    }

    @Test
    void transformaPelaFunctionRecebida() {
        assertEquals(List.of(2, 1, 2, 3), Consultas.transformar(PALAVRAS, String::length));
    }

    @Test
    void contaSoOsQueAtendemAoCriterio() {
        assertEquals(2, Consultas.contar(PALAVRAS, texto -> texto.length() == 2));
    }

    @Test
    void contaAgrupandoPelaChave() {
        Map<Integer, Long> porTamanho = Consultas.contarPor(PALAVRAS, String::length);

        assertEquals(2L, porTamanho.get(2));
        assertEquals(1L, porTamanho.get(3));
    }

    @Test
    void naoAlteraAListaOriginal() {
        Consultas.ordenar(PALAVRAS, Comparator.naturalOrder());

        assertTrue(PALAVRAS.getFirst().equals("bb"));
    }
}