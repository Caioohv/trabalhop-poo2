package br.edu.ifmg.agenda;

import br.edu.ifmg.agenda.log.LogConfig;
import br.edu.ifmg.agenda.view.TelaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        LogConfig.configurar();
        LOG.info("Iniciando Agenda de Compromissos");
        LOG.config("Java " + System.getProperty("java.version") + ", SO " + System.getProperty("os.name"));

        // qualquer exceção não tratada também vai para o log
        Thread.setDefaultUncaughtExceptionHandler((t, e) ->
                LOG.log(Level.SEVERE, "Exceção não tratada na thread " + t.getName() + ": " + e, e));

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            LOG.finer("Look and feel Nimbus aplicado");
        } catch (Exception e) {
            LOG.fine("Nimbus indisponível, usando o padrão: " + e.getMessage());
        }

        SwingUtilities.invokeLater(Main::abrirJanela);
    }

    private static void abrirJanela() {
        LOG.fine("Criando a janela principal na thread de eventos (EDT)");
        new TelaPrincipal().setVisible(true);
    }
}
