package br.edu.ifmg.agenda.log;

import java.util.Arrays;
import java.util.Set;
import java.util.logging.Filter;
import java.util.logging.LogRecord;
import java.util.stream.Collectors;

/**
 * Filter: decide, registro a registro, se um LogRecord deve ou não ser publicado.
 *
 * Descarta os registros vindos das classes listadas na propriedade de sistema
 * "agenda.log.ignorar" (nomes completos separados por vírgula). Por padrão a lista
 * é vazia, ou seja, nada é descartado.
 *
 * Exemplo: java -Dagenda.log.ignorar=br.edu.ifmg.agenda.dao.CompromissoDAO ...
 * (útil para "silenciar" uma classe barulhenta durante a depuração).
 */
public class FiltroClasses implements Filter {

    private final Set<String> ignoradas;

    public FiltroClasses(String listaSeparadaPorVirgula) {
        if (listaSeparadaPorVirgula == null || listaSeparadaPorVirgula.isBlank()) {
            this.ignoradas = Set.of();
        } else {
            this.ignoradas = Arrays.stream(listaSeparadaPorVirgula.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toUnmodifiableSet());
        }
    }

    @Override
    public boolean isLoggable(LogRecord record) {
        String classe = record.getSourceClassName();
        return classe == null || !ignoradas.contains(classe);
    }

    public Set<String> getIgnoradas() {
        return ignoradas;
    }
}
