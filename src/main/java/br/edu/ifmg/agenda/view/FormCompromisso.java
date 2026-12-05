package br.edu.ifmg.agenda.view;

import br.edu.ifmg.agenda.model.Compromisso;
import br.edu.ifmg.agenda.model.Situacao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.MaskFormatter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.logging.Logger;

/**
 * Diálogo de cadastro/alteração. Retorna o compromisso preenchido em
 * {@link #getResultado()} (ou null se o usuário cancelou).
 */
public class FormCompromisso extends JDialog {

    private static final Logger LOG = Logger.getLogger(FormCompromisso.class.getName());

    static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final JTextField txtDescricao = new JTextField(30);
    private final JFormattedTextField txtData = campoMascara("##/##/####");
    private final JFormattedTextField txtHorario = campoMascara("##:##");
    private final JTextField txtContato = new JTextField(20);
    private final JTextField txtTelefone = new JTextField(15);
    private final JComboBox<Situacao> cbSituacao = new JComboBox<>(Situacao.values());

    private final Compromisso original;
    private Compromisso resultado;

    /** @param compromisso null para cadastro; preenchido para alteração */
    public FormCompromisso(JFrame dono, Compromisso compromisso) {
        super(dono, compromisso == null ? "Novo compromisso" : "Alterar compromisso " + compromisso.getCodigo(), true);
        this.original = compromisso;
        montarTela();
        if (compromisso != null) {
            preencher(compromisso);
        }
        pack();
        setLocationRelativeTo(dono);
        LOG.finer("Formulário aberto em modo " + (compromisso == null ? "CADASTRO" : "ALTERAÇÃO"));
    }

    private static JFormattedTextField campoMascara(String mascara) {
        try {
            MaskFormatter f = new MaskFormatter(mascara);
            f.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(f);
            campo.setColumns(8);
            campo.setFocusLostBehavior(JFormattedTextField.PERSIST);
            return campo;
        } catch (ParseException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private void montarTela() {
        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        int linha = 0;
        adicionar(campos, linha++, "Descrição:", txtDescricao);
        adicionar(campos, linha++, "Data (dd/mm/aaaa):", txtData);
        adicionar(campos, linha++, "Horário (hh:mm):", txtHorario);
        adicionar(campos, linha++, "Contato:", txtContato);
        adicionar(campos, linha++, "WhatsApp (55+DDD+número):", txtTelefone);
        adicionar(campos, linha, "Situação:", cbSituacao);

        JButton btSalvar = new JButton("Salvar");
        JButton btCancelar = new JButton("Cancelar");
        btSalvar.addActionListener(this::onSalvar);
        btCancelar.addActionListener(this::onCancelar);
        getRootPane().setDefaultButton(btSalvar);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btSalvar);
        botoes.add(btCancelar);

        setLayout(new BorderLayout());
        add(campos, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void adicionar(JPanel painel, int linha, String rotulo, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.gridy = linha;
        g.gridx = 0;
        g.anchor = GridBagConstraints.EAST;
        painel.add(new JLabel(rotulo), g);
        g.gridx = 1;
        g.anchor = GridBagConstraints.WEST;
        g.fill = campo instanceof JTextField && !(campo instanceof JFormattedTextField)
                ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        g.weightx = 1;
        painel.add(campo, g);
    }

    private void preencher(Compromisso c) {
        txtDescricao.setText(c.getDescricao());
        txtData.setText(c.getData().format(DATA));
        txtHorario.setText(c.getHorario().format(HORA));
        txtContato.setText(c.getContato());
        txtTelefone.setText(c.getTelefone());
        cbSituacao.setSelectedItem(c.getSituacao());
    }

    private void onSalvar(ActionEvent e) {
        LOG.fine("Evento: clique em Salvar no formulário");
        try {
            Compromisso c = lerCampos();
            if (original != null) {
                c.setCodigo(original.getCodigo());
            }
            resultado = c;
            LOG.finer("Dados válidos: " + c);
            dispose();
        } catch (IllegalArgumentException ex) {
            LOG.fine("Validação falhou: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onCancelar(ActionEvent e) {
        LOG.fine("Evento: clique em Cancelar no formulário");
        resultado = null;
        dispose();
    }

    private Compromisso lerCampos() {
        String descricao = txtDescricao.getText().trim();
        String contato = txtContato.getText().trim();
        if (descricao.isEmpty()) {
            throw new IllegalArgumentException("Informe a descrição.");
        }
        if (contato.isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do contato.");
        }
        LocalDate data;
        LocalTime horario;
        try {
            data = LocalDate.parse(txtData.getText(), DATA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Data inválida: " + txtData.getText());
        }
        try {
            horario = LocalTime.parse(txtHorario.getText(), HORA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Horário inválido: " + txtHorario.getText());
        }
        String telefone = normalizarTelefone(txtTelefone.getText());
        return new Compromisso(descricao, data, horario, contato, telefone,
                (Situacao) cbSituacao.getSelectedItem());
    }

    /** Mantém só dígitos; se vier sem o 55 (DDD + número), acrescenta o código do Brasil. */
    static String normalizarTelefone(String texto) {
        String digitos = texto.replaceAll("\\D", "");
        if (digitos.length() == 10 || digitos.length() == 11) {
            digitos = "55" + digitos;
        }
        if (digitos.length() < 12 || digitos.length() > 13) {
            throw new IllegalArgumentException(
                    "Telefone inválido. Use 55 + DDD + número, ex.: 5531999999999");
        }
        return digitos;
    }

    public Compromisso getResultado() {
        return resultado;
    }
}
