package br.edu.ifmg.agenda.view;

import br.edu.ifmg.agenda.model.Compromisso;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class CompromissoTableModel extends AbstractTableModel {

    private static final Logger LOG = Logger.getLogger(CompromissoTableModel.class.getName());

    private static final String[] COLUNAS =
            {"Código", "Descrição", "Data", "Horário", "Contato", "Telefone", "Situação"};

    private List<Compromisso> dados = new ArrayList<>();

    public void setDados(List<Compromisso> novos) {
        this.dados = new ArrayList<>(novos);
        LOG.finer("Tabela atualizada com " + dados.size() + " linhas");
        fireTableDataChanged();
    }

    public Compromisso getCompromisso(int linhaModelo) {
        return dados.get(linhaModelo);
    }

    public List<Compromisso> getDados() {
        return dados;
    }

    @Override
    public int getRowCount() {
        return dados.size();
    }

    @Override
    public int getColumnCount() {
        return COLUNAS.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return COLUNAS[coluna];
    }

    @Override
    public Class<?> getColumnClass(int coluna) {
        return coluna == 0 ? Integer.class : Object.class;
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Compromisso c = dados.get(linha);
        return switch (coluna) {
            case 0 -> c.getCodigo();
            case 1 -> c.getDescricao();
            case 2 -> c.getData();
            case 3 -> c.getHorario();
            case 4 -> c.getContato();
            case 5 -> c.getTelefone();
            case 6 -> c.isAtrasado() ? "Atrasado" : c.getSituacao().toString();
            default -> null;
        };
    }
}
