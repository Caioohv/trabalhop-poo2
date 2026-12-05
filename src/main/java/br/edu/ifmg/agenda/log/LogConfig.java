package br.edu.ifmg.agenda.log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Configuração do java.util.logging da aplicação.
 *
 *   Logger "br.edu.ifmg.agenda"  (nível FINEST: aceita tudo)
 *     ├── FileHandler   -> logs/agenda.log  (nível ALL, MyFormatter, FiltroClasses)
 *     └── ConsoleHandler -> System.err      (nível INFO, MyFormatter)
 *
 * Os loggers de cada classe (ex.: "br.edu.ifmg.agenda.dao.CompromissoDAO") são
 * filhos desse logger na hierarquia e repassam seus registros para ele.
 */
public final class LogConfig {

    public static final String NOME_LOGGER_APP = "br.edu.ifmg.agenda";
    public static final Path ARQUIVO_LOG = Path.of("logs", "agenda.log");

    /*
     * Referência forte: o LogManager guarda os loggers por referência fraca.
     * Sem este campo, o logger configurado poderia ser coletado pelo GC e
     * perderíamos nível e handlers.
     */
    private static Logger loggerApp;

    private LogConfig() {
    }

    public static synchronized void configurar() {
        if (loggerApp != null) {
            return; // já configurado
        }
        Logger logger = Logger.getLogger(NOME_LOGGER_APP);
        logger.setLevel(Level.FINEST);
        logger.setUseParentHandlers(false); // não repassa ao logger raiz (evita saída duplicada)

        try {
            Files.createDirectories(ARQUIVO_LOG.getParent());

            // append=true: mantém o histórico de execuções anteriores
            FileHandler arquivo = new FileHandler(ARQUIVO_LOG.toString(), true);
            arquivo.setEncoding("UTF-8");
            arquivo.setLevel(Level.ALL);
            arquivo.setFormatter(new MyFormatter());
            arquivo.setFilter(new FiltroClasses(System.getProperty("agenda.log.ignorar")));
            logger.addHandler(arquivo);
        } catch (IOException e) {
            System.err.println("Não foi possível criar o arquivo de log: " + e.getMessage());
        }

        Handler console = new ConsoleHandler();
        console.setLevel(Level.INFO);
        console.setFormatter(new MyFormatter());
        logger.addHandler(console);

        loggerApp = logger;
        logger.info("Logging configurado. Arquivo: " + ARQUIVO_LOG.toAbsolutePath());
        logger.config("Nível do logger=" + logger.getLevel() + ", handlers=" + logger.getHandlers().length);
    }

    /** Fecha os handlers (libera o arquivo .lck). Chamar ao encerrar a aplicação. */
    public static synchronized void encerrar() {
        if (loggerApp == null) {
            return;
        }
        loggerApp.info("Encerrando aplicação");
        for (Handler h : loggerApp.getHandlers()) {
            h.close();
            loggerApp.removeHandler(h);
        }
        loggerApp = null;
    }
}
