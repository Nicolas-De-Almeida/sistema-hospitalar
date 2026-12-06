package trabalhoPratico.sistemaHospitalar.util;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

// Operações genéricas de filtro, ordenação, conversão e contagem.
public final class Consultas {

    private Consultas() {
    }

    public static <T> List<T> filtrar(Collection<T> itens, Predicate<? super T> criterio) {
        return itens.stream()
                .filter(criterio)
                .toList();
    }

    public static <T> List<T> ordenar(Collection<T> itens, Comparator<? super T> ordem) {
        return itens.stream()
                .sorted(ordem)
                .toList();
    }

    public static <T, R> List<R> transformar(Collection<T> itens, Function<? super T, ? extends R> conversor) {
        return itens.stream()
                .<R>map(conversor)
                .toList();
    }

    public static <T> long contar(Collection<T> itens, Predicate<? super T> criterio) {
        return itens.stream()
                .filter(criterio)
                .count();
    }

    // Agrupa pelo valor devolvido por "chave" e conta quantos itens em cada grupo
    public static <T, K> Map<K, Long> contarPor(Collection<T> itens, Function<? super T, ? extends K> chave) {
        return itens.stream()
                .collect(Collectors.groupingBy(chave, LinkedHashMap::new, Collectors.counting()));
    }
}