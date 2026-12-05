package br.edu.ifmg.agenda.log;

import java.util.Date;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

/**
 * Formatador de mensagens de logs para envio a arquivos (1 por linha).
 * Classe fornecida na especificação do trabalho.
 *
 * Atenção: usa record.getMessage() (e não formatMessage), então mensagens com
 * parâmetros "{0}" sairiam literais. Por isso o projeto monta as mensagens por
 * concatenação / Supplier.
 */
public class MyFormatter extends Formatter {
    @Override
    public String format(LogRecord record) {
        return record.getThreadID() + "::"
                + record.getLevel() + "::"
                + record.getSourceClassName() + "::"
                + record.getSourceMethodName() + "::"
                + new Date(record.getMillis()) + "::"
                + record.getMessage() + "\n";
    }
}
