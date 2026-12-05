package br.edu.ifmg.agenda.view;

import br.edu.ifmg.agenda.command.AlterarCompromissoCommand;
import br.edu.ifmg.agenda.command.CadastrarCompromissoCommand;
import br.edu.ifmg.agenda.command.Command;
import br.edu.ifmg.agenda.command.ExcluirCompromissoCommand;
import br.edu.ifmg.agenda.command.GerenciadorComandos;
import br.edu.ifmg.agenda.command.LembreteWhatsAppCommand;
import br.edu.ifmg.agenda.command.MarcarConcluidoCommand;
import br.edu.ifmg.agenda.dao.CompromissoDAO;
import br.edu.ifmg.agenda.log.LogConfig;
import br.edu.ifmg.agenda.model.Compromisso;
import br.edu.ifmg.agenda.model.Situacao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.text.MaskFormatter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Janela principal: tabela de compromissos, filtros e botões de ação.
 * Cada evento do usuário é registrado no log (nível FINE).
 * As operações de escrita passam sempre pelo GerenciadorComandos (padrão Command).
 */
public class TelaPrincipal extends JFrame {

    private static final Logger LOG = Logger.getLogger(TelaPrincipal.class.getName());

    enum Filtro {
        TODOS("Todos"), PENDENTES("Pendentes"), CONCLUIDOS("Concluídos"),
        ATRASADOS("Atrasados"), POR_DATA("Por data");

        private final String rotulo;

        Filtro(String rotulo) {
            this.rotulo = rotulo;
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    private final CompromissoDAO dao = new CompromissoDAO();
    private final GerenciadorComandos gerenciador = new GerenciadorComandos();

    private final CompromissoTableModel modelo = new CompromissoTableModel();
    private final JTable tabela = new JTable(modelo);
    private final JComboBox<Filtro> cbFiltro = new JComboBox<>(Filtro.values());
    private final JFormattedTextField txtDataFiltro = campoData();
    private final JLabel lblStatus = new JLabel(" ");

    public TelaPrincipal() {
        super("Agenda de Compromissos");
        LOG.finer("Construindo a janela principal");
        montarTela();
        recarregar();
    }

    // ------------------------------------------------------------------ montagem

    private void montarTela() {
        // filtros
        JButton btFiltrar = new JButton("Filtrar");
        JButton btAtualizar = new JButton("Atualizar");
        cbFiltro.addActionListener(this::onFiltroAlterado);
        btFiltrar.addActionListener(this::onFiltrar);
        btAtualizar.addActionListener(this::onAtualizar);
        txtDataFiltro.setText(LocalDate.now().format(FormCompromisso.DATA));
        txtDataFiltro.setEnabled(false);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Exibir:"));
        topo.add(cbFiltro);
        topo.add(new JLabel("Data:"));
        topo.add(txtDataFiltro);
        topo.add(btFiltrar);
        topo.add(btAtualizar);

        // tabela
        CompromissoCellRenderer renderer = new CompromissoCellRenderer(modelo);
        tabela.setDefaultRenderer(Object.class, renderer);
        tabela.setDefaultRenderer(Integer.class, renderer);
        tabela.setAutoCreateRowSorter(true);
        tabela.setRowHeight(24);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabela.getSelectionModel().addListSelectionListener(this::onSelecaoAlterada);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    LOG.fine("Evento: duplo clique na linha " + tabela.getSelectedRow());
                    editar();
                }
            }
        });

        // ações
        JButton btNovo = new JButton("Novo");
        JButton btEditar = new JButton("Editar");
        JButton btExcluir = new JButton("Excluir");
        JButton btConcluir = new JButton("Marcar concluído");
        JButton btWhats = new JButton("Lembrete WhatsApp");
        btNovo.addActionListener(this::onNovo);
        btEditar.addActionListener(this::onEditar);
        btExcluir.addActionListener(this::onExcluir);
        btConcluir.addActionListener(this::onConcluir);
        btWhats.addActionListener(this::onLembreteWhatsApp);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acoes.add(btNovo);
        acoes.add(btEditar);
        acoes.add(btExcluir);
        acoes.add(btConcluir);
        acoes.add(btWhats);

        JLabel legenda = new JLabel("<html><span style='background:#FFCDCD'>&nbsp;atrasado&nbsp;</span>"
                + "&nbsp;&nbsp;<span style='background:#CDF0CD'>&nbsp;concluído&nbsp;</span></html>");
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(acoes, BorderLayout.NORTH);
        rodape.add(lblStatus, BorderLayout.WEST);
        rodape.add(legenda, BorderLayout.EAST);
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 8, 6, 8));

        setLayout(new BorderLayout());
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                LOG.fine("Evento: janela principal aberta");
            }

            @Override
            public void windowClosing(WindowEvent e) {
                LOG.fine("Evento: usuário fechou a janela principal");
                LogConfig.encerrar();
            }
        });
        setMinimumSize(new Dimension(820, 420));
        setSize(980, 520);
        setLocationRelativeTo(null);
    }

    private static JFormattedTextField campoData() {
        try {
            MaskFormatter f = new MaskFormatter("##/##/####");
            f.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(f);
            campo.setColumns(8);
            campo.setFocusLostBehavior(JFormattedTextField.PERSIST);
            return campo;
        } catch (ParseException e) {
            throw new IllegalArgumentException(e);
        }
    }

    // ------------------------------------------------------------------ eventos

    private void onFiltroAlterado(ActionEvent e) {
        Filtro f = (Filtro) cbFiltro.getSelectedItem();
        LOG.fine("Evento: filtro alterado para " + f.name());
        txtDataFiltro.setEnabled(f == Filtro.POR_DATA);
        if (f != Filtro.POR_DATA) {
            recarregar();
        }
    }

    private void onFiltrar(ActionEvent e) {
        LOG.fine("Evento: clique em Filtrar (filtro=" + ((Filtro) cbFiltro.getSelectedItem()).name()
                + ", data=" + txtDataFiltro.getText() + ")");
        recarregar();
    }

    private void onAtualizar(ActionEvent e) {
        LOG.fine("Evento: clique em Atualizar");
        recarregar();
    }

    private void onSelecaoAlterada(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        Compromisso c = selecionado();
        if (c != null) {
            LOG.finer("Evento: linha selecionada -> código " + c.getCodigo());
            LOG.finest("Selecionado: " + c);
        }
    }

    private void onNovo(ActionEvent e) {
        LOG.fine("Evento: clique em Novo");
        FormCompromisso form = new FormCompromisso(this, null);
        form.setVisible(true); // modal: bloqueia até fechar
        Compromisso novo = form.getResultado();
        if (novo == null) {
            LOG.fine("Cadastro cancelado pelo usuário");
            return;
        }
        if (executar(new CadastrarCompromissoCommand(dao, novo))) {
            recarregar();
            status("Compromisso cadastrado (código " + novo.getCodigo() + ")");
        }
    }

    private void onEditar(ActionEvent e) {
        LOG.fine("Evento: clique em Editar");
        editar();
    }

    private void editar() {
        Compromisso c = selecionadoOuAvisa();
        if (c == null) {
            return;
        }
        LOG.finer("Abrindo formulário de alteração para o código " + c.getCodigo());
        FormCompromisso form = new FormCompromisso(this, c);
        form.setVisible(true);
        Compromisso alterado = form.getResultado();
        if (alterado == null) {
            LOG.fine("Alteração cancelada pelo usuário");
            return;
        }
        if (executar(new AlterarCompromissoCommand(dao, alterado))) {
            recarregar();
            status("Compromisso " + alterado.getCodigo() + " alterado");
        }
    }

    private void onExcluir(ActionEvent e) {
        LOG.fine("Evento: clique em Excluir");
        Compromisso c = selecionadoOuAvisa();
        if (c == null) {
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "Excluir o compromisso \"" + c.getDescricao() + "\"?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        LOG.fine("Confirmação de exclusão do código " + c.getCodigo() + ": "
                + (resp == JOptionPane.YES_OPTION ? "SIM" : "NÃO"));
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        if (executar(new ExcluirCompromissoCommand(dao, c.getCodigo()))) {
            recarregar();
            status("Compromisso " + c.getCodigo() + " excluído");
        }
    }

    private void onConcluir(ActionEvent e) {
        LOG.fine("Evento: clique em Marcar concluído");
        Compromisso c = selecionadoOuAvisa();
        if (c == null) {
            return;
        }
        if (c.getSituacao() == Situacao.CONCLUIDO) {
            LOG.fine("Código " + c.getCodigo() + " já estava concluído; nada a fazer");
            JOptionPane.showMessageDialog(this, "Este compromisso já está concluído.");
            return;
        }
        if (executar(new MarcarConcluidoCommand(dao, c.getCodigo()))) {
            recarregar();
            status("Compromisso " + c.getCodigo() + " concluído");
        }
    }

    private void onLembreteWhatsApp(ActionEvent e) {
        LOG.fine("Evento: clique em Lembrete WhatsApp");
        Compromisso c = selecionadoOuAvisa();
        if (c == null) {
            return;
        }
        JTextArea txtMensagem = new JTextArea(LembreteWhatsAppCommand.mensagemPadrao(c), 5, 40);
        txtMensagem.setLineWrap(true);
        txtMensagem.setWrapStyleWord(true);
        Object[] conteudo = {
                "Para: " + c.getContato() + " (" + c.getTelefone() + ")",
                "Mensagem (pode editar):",
                new JScrollPane(txtMensagem)
        };
        int resp = JOptionPane.showConfirmDialog(this, conteudo, "Preparar lembrete",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        LOG.fine("Confirmação do lembrete para o código " + c.getCodigo() + ": "
                + (resp == JOptionPane.OK_OPTION ? "OK" : "CANCELADO"));
        if (resp != JOptionPane.OK_OPTION) {
            return;
        }
        if (executar(new LembreteWhatsAppCommand(c, txtMensagem.getText().trim()))) {
            status("WhatsApp aberto no navegador para " + c.getContato() + "; confirme o envio por lá");
        }
    }

    // ------------------------------------------------------------------ auxiliares

    /** Repassa o comando ao invoker; mostra o erro ao usuário se falhar. */
    private boolean executar(Command comando) {
        try {
            gerenciador.executar(comando);
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível concluir a operação:\n" + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Busca no banco conforme o filtro escolhido e atualiza a JTable. */
    private void recarregar() {
        Filtro f = (Filtro) cbFiltro.getSelectedItem();
        LOG.finer("Recarregando tabela com filtro " + f.name());
        try {
            List<Compromisso> lista = switch (f) {
                case TODOS -> dao.listarTodos();
                case PENDENTES -> dao.listarPorSituacao(Situacao.PENDENTE);
                case CONCLUIDOS -> dao.listarPorSituacao(Situacao.CONCLUIDO);
                case ATRASADOS -> dao.listarAtrasados();
                case POR_DATA -> dao.listarPorData(lerDataFiltro());
            };
            modelo.setDados(lista);
            long atrasados = lista.stream().filter(Compromisso::isAtrasado).count();
            status(lista.size() + " compromisso(s) exibido(s), " + atrasados + " atrasado(s)  |  filtro: " + f);
        } catch (IllegalArgumentException ex) {
            LOG.fine("Data do filtro inválida: " + txtDataFiltro.getText());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Filtro", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Erro ao consultar o banco: " + ex.getMessage(), ex);
            JOptionPane.showMessageDialog(this, "Erro ao consultar o banco de dados:\n" + ex.getMessage()
                    + "\n\nO container do PostgreSQL está rodando? (docker compose up -d)",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate lerDataFiltro() {
        try {
            return LocalDate.parse(txtDataFiltro.getText(), FormCompromisso.DATA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Data inválida no filtro: " + txtDataFiltro.getText());
        }
    }

    private Compromisso selecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : modelo.getCompromisso(tabela.convertRowIndexToModel(linha));
    }

    private Compromisso selecionadoOuAvisa() {
        Compromisso c = selecionado();
        if (c == null) {
            LOG.fine("Nenhuma linha selecionada; ação ignorada");
            JOptionPane.showMessageDialog(this, "Selecione um compromisso na tabela.");
        } else {
            LOG.finer("Compromisso selecionado: código " + c.getCodigo());
        }
        return c;
    }

    private void status(String texto) {
        lblStatus.setText(texto);
        LOG.finest("Barra de status: " + texto);
    }
}
