package br.edu.ifmg.agenda.command;

import br.edu.ifmg.agenda.dao.CompromissoDAO;
import br.edu.ifmg.agenda.model.Compromisso;

import java.util.logging.Logger;

public class CadastrarCompromissoCommand implements Command {

    private static final Logger LOG = Logger.getLogger(CadastrarCompromissoCommand.class.getName());

    private final CompromissoDAO dao;
    private final Compromisso compromisso;

    public CadastrarCompromissoCommand(CompromissoDAO dao, Compromisso compromisso) {
        this.dao = dao;
        this.compromisso = compromisso;
        LOG.finest("Comando criado para: " + compromisso);
    }

    @Override
    public void executar() throws Exception {
        LOG.fine("Cadastrando compromisso \"" + compromisso.getDescricao() + "\"");
        dao.inserir(compromisso);
        LOG.fine("Compromisso cadastrado com código " + compromisso.getCodigo());
    }

    @Override
    public String getDescricao() {
        return "Cadastrar \"" + compromisso.getDescricao() + "\"";
    }

    public Compromisso getCompromisso() {
        return compromisso;
    }
}
