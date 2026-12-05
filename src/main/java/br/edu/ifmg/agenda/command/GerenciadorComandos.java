package br.edu.ifmg.agenda.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Invoker do padrão Command: recebe comandos da interface e os executa,
 * registrando cada execução no log e no histórico.
 */
public class GerenciadorComandos {

    private static final Logger LOG = Logger.getLogger(GerenciadorComandos.class.getName());

    private final List<String> historico = new ArrayList<>();

    public void executar(Command comando) throws Exception {
        String nome = comando.getClass().getSimpleName();
        LOG.fine("Executando comando " + nome + ": " + comando.getDescricao());
        long inicio = System.nanoTime();
        try {
            comando.executar();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Falha no comando " + nome + ": " + e, e);
            throw e;
        }
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        historico.add(comando.getDescricao());
        LOG.fine("Comando " + nome + " concluído em " + ms + " ms");
        LOG.finest("Histórico de comandos (" + historico.size() + "): " + historico);
    }

    public List<String> getHistorico() {
        return Collections.unmodifiableList(historico);
    }
}
