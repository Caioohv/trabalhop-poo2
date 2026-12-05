package br.edu.ifmg.agenda.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Compromisso {

    private Integer codigo;          // gerado pelo banco (SERIAL)
    private String descricao;
    private LocalDate data;
    private LocalTime horario;
    private String contato;
    private String telefone;         // formato WhatsApp: 55 + DDD + número, só dígitos
    private Situacao situacao = Situacao.PENDENTE;

    public Compromisso() {
    }

    public Compromisso(String descricao, LocalDate data, LocalTime horario,
                       String contato, String telefone, Situacao situacao) {
        this.descricao = descricao;
        this.data = data;
        this.horario = horario;
        this.contato = contato;
        this.telefone = telefone;
        this.situacao = situacao;
    }

    /** Pendente e com data/hora anterior ao momento informado. */
    public boolean isAtrasado(LocalDateTime agora) {
        return situacao == Situacao.PENDENTE
                && LocalDateTime.of(data, horario).isBefore(agora);
    }

    public boolean isAtrasado() {
        return isAtrasado(LocalDateTime.now());
    }

    public Integer getCodigo() { return codigo; }
    public void setCodigo(Integer codigo) { this.codigo = codigo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getHorario() { return horario; }
    public void setHorario(LocalTime horario) { this.horario = horario; }

    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public Situacao getSituacao() { return situacao; }
    public void setSituacao(Situacao situacao) { this.situacao = situacao; }

    @Override
    public String toString() {
        return "Compromisso[codigo=" + codigo + ", descricao=" + descricao
                + ", data=" + data + ", horario=" + horario + ", contato=" + contato
                + ", telefone=" + telefone + ", situacao=" + situacao.name() + "]";
    }
}
