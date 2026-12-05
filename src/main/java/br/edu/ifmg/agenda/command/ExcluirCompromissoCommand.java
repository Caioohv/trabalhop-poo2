package br.edu.ifmg.agenda.command;

import br.edu.ifmg.agenda.dao.CompromissoDAO;

import java.util.logging.Logger;

public class ExcluirCompromissoCommand implements Command {

    private static final Logger LOG = Logger.getLogger(ExcluirCompromissoCommand.class.getName());

    private final CompromissoDAO dao;
    private final int codigo;

    public ExcluirCompromissoCommand(CompromissoDAO dao, int codigo) {
        this.dao = dao;
        this.codigo = codigo;
        LOG.finest("Comando criado para o código " + codigo);
    }

    @Override
    public void executar() throws Exception {
        LOG.fine("Excluindo compromisso código " + codigo);
        if (!dao.excluir(codigo)) {
            throw new IllegalStateException("Compromisso " + codigo + " não encontrado no banco");
        }
        LOG.fine("Compromisso código " + codigo + " excluído");
    }

    @Override
    public String getDescricao() {
        return "Excluir código " + codigo;
    }
}
