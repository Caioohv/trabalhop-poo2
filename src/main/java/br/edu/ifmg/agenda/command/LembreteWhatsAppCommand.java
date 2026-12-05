package br.edu.ifmg.agenda.command;

import br.edu.ifmg.agenda.model.Compromisso;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

/**
 * Prepara o lembrete e abre a conversa no WhatsApp (wa.me) no navegador,
 * com a mensagem já preenchida. O envio em si é confirmado pelo usuário no WhatsApp.
 */
public class LembreteWhatsAppCommand implements Command {

    private static final Logger LOG = Logger.getLogger(LembreteWhatsAppCommand.class.getName());
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final Compromisso compromisso;
    private final String mensagem;

    /** Usa a mensagem padrão. */
    public LembreteWhatsAppCommand(Compromisso compromisso) {
        this(compromisso, mensagemPadrao(compromisso));
    }

    /** Usa uma mensagem editada pelo usuário. */
    public LembreteWhatsAppCommand(Compromisso compromisso, String mensagem) {
        this.compromisso = compromisso;
        this.mensagem = mensagem;
        LOG.finest("Comando criado para o código " + compromisso.getCodigo());
    }

    public static String mensagemPadrao(Compromisso c) {
        return "Olá, " + c.getContato() + "! Passando para lembrar do compromisso \""
                + c.getDescricao() + "\" no dia " + c.getData().format(DATA)
                + " às " + c.getHorario().format(HORA) + ".";
    }

    /** Monta a URL https://wa.me/<telefone>?text=<mensagem codificada>. */
    public String montarUrl() {
        String telefone = compromisso.getTelefone().replaceAll("\\D", "");
        // URLEncoder troca espaço por "+"; "%20" é mais seguro para o wa.me
        String texto = URLEncoder.encode(mensagem, StandardCharsets.UTF_8).replace("+", "%20");
        String url = "https://wa.me/" + telefone + "?text=" + texto;
        LOG.finest("Telefone normalizado=" + telefone + ", mensagem codificada=" + texto);
        return url;
    }

    @Override
    public void executar() throws Exception {
        LOG.fine("Preparando lembrete para " + compromisso.getContato() + " (código " + compromisso.getCodigo() + ")");
        LOG.finer("Mensagem: " + mensagem);
        String url = montarUrl();
        LOG.fine("URL do WhatsApp: " + url);
        abrirNavegador(url);
        LOG.fine("Navegador aberto; o envio será confirmado pelo usuário no WhatsApp");
    }

    private void abrirNavegador(String url) throws Exception {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            LOG.finer("Abrindo com java.awt.Desktop.browse");
            Desktop.getDesktop().browse(new URI(url));
        } else {
            // Alguns ambientes Linux não suportam Desktop.browse: usa o xdg-open
            LOG.finer("Desktop.browse indisponível; usando xdg-open");
            try {
                new ProcessBuilder("xdg-open", url).start();
            } catch (IOException e) {
                throw new IOException("Não foi possível abrir o navegador: " + e.getMessage(), e);
            }
        }
    }

    @Override
    public String getDescricao() {
        return "Lembrete WhatsApp código " + compromisso.getCodigo();
    }
}
