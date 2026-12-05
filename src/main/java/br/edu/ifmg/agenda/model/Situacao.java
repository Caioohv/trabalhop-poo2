package br.edu.ifmg.agenda.model;

public enum Situacao {
    PENDENTE("Pendente"),
    CONCLUIDO("Concluído");

    private final String rotulo;

    Situacao(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
