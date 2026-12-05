package br.edu.ifmg.agenda.dao;

import br.edu.ifmg.agenda.model.Compromisso;
import br.edu.ifmg.agenda.model.Situacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Acesso ao banco (JDBC) para a tabela compromisso.
 * Também é o "receiver" dos comandos do padrão Command.
 *
 * Níveis de log usados:
 *   FINER  -> entrada/saída dos métodos (entering/exiting)
 *   FINE   -> SQL executado e resultado (linhas afetadas, código gerado, qtd. lida)
 *   FINEST -> parâmetros e cada registro lido
 */
public class CompromissoDAO {

    private static final Logger LOG = Logger.getLogger(CompromissoDAO.class.getName());
    private static final String CLASSE = CompromissoDAO.class.getName();

    private static final String SELECT_BASE =
            "SELECT codigo, descricao, data, horario, contato, telefone, situacao FROM compromisso";
    private static final String ORDEM = " ORDER BY data, horario";

    // ------------------------------------------------------------- escrita

    public Compromisso inserir(Compromisso c) throws SQLException {
        LOG.entering(CLASSE, "inserir");
        String sql = "INSERT INTO compromisso (descricao, data, horario, contato, telefone, situacao)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        LOG.fine("SQL: " + sql);
        LOG.finest(() -> "Parâmetros: " + c);
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"codigo"})) {
            preencher(ps, c);
            int linhas = ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    c.setCodigo(chaves.getInt("codigo"));
                }
            }
            LOG.fine("Linhas inseridas: " + linhas + ", código gerado pelo banco: " + c.getCodigo());
        }
        LOG.exiting(CLASSE, "inserir");
        return c;
    }

    public boolean alterar(Compromisso c) throws SQLException {
        LOG.entering(CLASSE, "alterar");
        String sql = "UPDATE compromisso SET descricao = ?, data = ?, horario = ?, contato = ?,"
                + " telefone = ?, situacao = ? WHERE codigo = ?";
        LOG.fine("SQL: " + sql);
        LOG.finest(() -> "Parâmetros: " + c);
        int linhas;
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            ps.setInt(7, c.getCodigo());
            linhas = ps.executeUpdate();
        }
        LOG.fine("Linhas alteradas: " + linhas + " (código " + c.getCodigo() + ")");
        LOG.exiting(CLASSE, "alterar");
        return linhas > 0;
    }

    public boolean excluir(int codigo) throws SQLException {
        LOG.entering(CLASSE, "excluir");
        String sql = "DELETE FROM compromisso WHERE codigo = ?";
        LOG.fine("SQL: " + sql);
        LOG.finest("Parâmetro codigo=" + codigo);
        int linhas;
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            linhas = ps.executeUpdate();
        }
        LOG.fine("Linhas excluídas: " + linhas + " (código " + codigo + ")");
        LOG.exiting(CLASSE, "excluir");
        return linhas > 0;
    }

    public boolean marcarConcluido(int codigo) throws SQLException {
        LOG.entering(CLASSE, "marcarConcluido");
        String sql = "UPDATE compromisso SET situacao = ? WHERE codigo = ?";
        LOG.fine("SQL: " + sql);
        LOG.finest("Parâmetro codigo=" + codigo);
        int linhas;
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, Situacao.CONCLUIDO.name());
            ps.setInt(2, codigo);
            linhas = ps.executeUpdate();
        }
        LOG.fine("Linhas marcadas como concluídas: " + linhas + " (código " + codigo + ")");
        LOG.exiting(CLASSE, "marcarConcluido");
        return linhas > 0;
    }

    // ------------------------------------------------------------- consulta

    public Compromisso buscarPorCodigo(int codigo) throws SQLException {
        LOG.entering(CLASSE, "buscarPorCodigo");
        String sql = SELECT_BASE + " WHERE codigo = ?";
        LOG.fine("SQL: " + sql);
        LOG.finest("Parâmetro codigo=" + codigo);
        Compromisso c = null;
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c = mapear(rs);
                }
            }
        }
        LOG.fine(c == null ? "Nenhum compromisso com código " + codigo : "Encontrado: " + c);
        LOG.exiting(CLASSE, "buscarPorCodigo");
        return c;
    }

    public List<Compromisso> listarTodos() throws SQLException {
        LOG.entering(CLASSE, "listarTodos");
        List<Compromisso> lista = consultar("listarTodos", SELECT_BASE + ORDEM);
        LOG.exiting(CLASSE, "listarTodos");
        return lista;
    }

    /** Filtro: compromissos de uma data específica. */
    public List<Compromisso> listarPorData(LocalDate data) throws SQLException {
        LOG.entering(CLASSE, "listarPorData");
        LOG.finest("Parâmetro data=" + data);
        List<Compromisso> lista = consultar("listarPorData",
                SELECT_BASE + " WHERE data = ?" + ORDEM, data);
        LOG.exiting(CLASSE, "listarPorData");
        return lista;
    }

    /** Filtro: compromissos pendentes ou concluídos. */
    public List<Compromisso> listarPorSituacao(Situacao situacao) throws SQLException {
        LOG.entering(CLASSE, "listarPorSituacao");
        LOG.finest("Parâmetro situacao=" + situacao.name());
        List<Compromisso> lista = consultar("listarPorSituacao",
                SELECT_BASE + " WHERE situacao = ?" + ORDEM, situacao.name());
        LOG.exiting(CLASSE, "listarPorSituacao");
        return lista;
    }

    /**
     * Filtro: pendentes cuja data/hora já passou.
     * O "agora" vem do Java (e não do relógio do servidor, que no container é UTC),
     * para ficar consistente com Compromisso.isAtrasado().
     */
    public List<Compromisso> listarAtrasados() throws SQLException {
        LOG.entering(CLASSE, "listarAtrasados");
        LocalDateTime agora = LocalDateTime.now();
        LOG.finest("Momento de referência (agora)=" + agora);
        List<Compromisso> lista = consultar("listarAtrasados",
                SELECT_BASE + " WHERE situacao = ? AND (data + horario) < ?" + ORDEM,
                Situacao.PENDENTE.name(), agora);
        LOG.exiting(CLASSE, "listarAtrasados");
        return lista;
    }

    // ------------------------------------------------------------- auxiliares

    private List<Compromisso> consultar(String metodo, String sql, Object... params) throws SQLException {
        LOG.logp(Level.FINE, CLASSE, metodo, "SQL: " + sql);
        List<Compromisso> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Compromisso c = mapear(rs);
                    LOG.logp(Level.FINEST, CLASSE, metodo, "Lido: " + c);
                    lista.add(c);
                }
            }
        }
        LOG.logp(Level.FINE, CLASSE, metodo, "Registros retornados: " + lista.size());
        return lista;
    }

    private void preencher(PreparedStatement ps, Compromisso c) throws SQLException {
        ps.setString(1, c.getDescricao());
        ps.setObject(2, c.getData());
        ps.setObject(3, c.getHorario());
        ps.setString(4, c.getContato());
        ps.setString(5, c.getTelefone());
        ps.setString(6, c.getSituacao().name());
    }

    private Compromisso mapear(ResultSet rs) throws SQLException {
        Compromisso c = new Compromisso();
        c.setCodigo(rs.getInt("codigo"));
        c.setDescricao(rs.getString("descricao"));
        c.setData(rs.getObject("data", LocalDate.class));
        c.setHorario(rs.getObject("horario", LocalTime.class));
        c.setContato(rs.getString("contato"));
        c.setTelefone(rs.getString("telefone"));
        c.setSituacao(Situacao.valueOf(rs.getString("situacao")));
        return c;
    }
}
