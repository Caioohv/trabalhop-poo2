package br.edu.ifmg.agenda.command;

import br.edu.ifmg.agenda.dao.CompromissoDAO;

import java.util.logging.Logger;

public class MarcarConcluidoCommand implements Command {

    private static final Logger LOG = Logger.getLogger(MarcarConcluidoCommand.class.getName());

    private final CompromissoDAO dao;
    private final int codigo;

    public MarcarConcluidoCommand(CompromissoDAO dao, int codigo) {
        this.dao = dao;
        this.codigo = codigo;
        LOG.finest("Comando criado para o código " + codigo);
    }

    @Override
    public void executar() throws Exception {
        LOG.fine("Marcando compromisso código " + codigo + " como CONCLUIDO");
        if (!dao.marcarConcluido(codigo)) {
            throw new IllegalStateException("Compromisso " + codigo + " não encontrado no banco");
        }
        LOG.fine("Compromisso código " + codigo + " concluído");
    }

    @Override
    public String getDescricao() {
        return "Concluir código " + codigo;
    }
}
