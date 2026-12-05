package br.edu.ifmg.agenda.command;

/**
 * Padrão Command: encapsula uma operação (e seus dados) em um objeto.
 * A interface gráfica (cliente) cria o comando; o GerenciadorComandos (invoker)
 * o executa; o CompromissoDAO (receiver) realiza o trabalho.
 */
public interface Command {

    void executar() throws Exception;

    /** Texto curto para logs e histórico. */
    String getDescricao();
}
