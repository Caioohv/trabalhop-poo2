package br.edu.ifmg.agenda.view;

import br.edu.ifmg.agenda.model.Compromisso;
import br.edu.ifmg.agenda.model.Situacao;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Destaca as linhas: atrasados em vermelho, concluídos em verde.
 * (Sem logs aqui de propósito: o renderer é chamado a cada repintura da tabela.)
 */
public class CompromissoCellRenderer extends DefaultTableCellRenderer {

    static final Color COR_ATRASADO = new Color(255, 205, 205);
    static final Color COR_CONCLUIDO = new Color(205, 240, 205);

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final CompromissoTableModel modelo;

    public CompromissoCellRenderer(CompromissoTableModel modelo) {
        this.modelo = modelo;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
                                                   boolean foco, int linha, int coluna) {
        // limpa cores da chamada anterior (o mesmo componente é reutilizado)
        setBackground(null);
        setForeground(null);

        Object texto = valor;
        if (valor instanceof LocalDate d) {
            texto = d.format(DATA);
        } else if (valor instanceof LocalTime t) {
            texto = t.format(HORA);
        }
        Component comp = super.getTableCellRendererComponent(tabela, texto, selecionado, foco, linha, coluna);

        Compromisso c = modelo.getCompromisso(tabela.convertRowIndexToModel(linha));
        boolean atrasado = c.isAtrasado();
        if (!selecionado) {
            if (atrasado) {
                comp.setBackground(COR_ATRASADO);
            } else if (c.getSituacao() == Situacao.CONCLUIDO) {
                comp.setBackground(COR_CONCLUIDO);
            }
        }
        comp.setFont(comp.getFont().deriveFont(atrasado ? Font.BOLD : Font.PLAIN));
        setHorizontalAlignment(coluna == 1 || coluna == 4 ? SwingConstants.LEFT : SwingConstants.CENTER);
        return comp;
    }
}
