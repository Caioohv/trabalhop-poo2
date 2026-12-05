package br.edu.ifmg.agenda.command;

import br.edu.ifmg.agenda.dao.CompromissoDAO;
import br.edu.ifmg.agenda.model.Compromisso;

import java.util.logging.Logger;

public class AlterarCompromissoCommand implements Command {

    private static final Logger LOG = Logger.getLogger(AlterarCompromissoCommand.class.getName());

    private final CompromissoDAO dao;
    private final Compromisso compromisso;

    public AlterarCompromissoCommand(CompromissoDAO dao, Compromisso compromisso) {
        this.dao = dao;
        this.compromisso = compromisso;
        LOG.finest("Comando criado para: " + compromisso);
    }

    @Override
    public void executar() throws Exception {
        LOG.fine("Alterando compromisso código " + compromisso.getCodigo());
        if (!dao.alterar(compromisso)) {
            throw new IllegalStateException("Compromisso " + compromisso.getCodigo() + " não encontrado no banco");
        }
        LOG.fine("Compromisso código " + compromisso.getCodigo() + " alterado");
    }

    @Override
    public String getDescricao() {
        return "Alterar código " + compromisso.getCodigo();
    }
}
