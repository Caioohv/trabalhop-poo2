package br.edu.ifmg.agenda.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Fornece conexões JDBC com o PostgreSQL.
 * Lê url/usuário/senha de db.properties (classpath); cada valor pode ser
 * sobrescrito por propriedade de sistema (ex.: -Ddb.url=...).
 */
public final class ConnectionFactory {

    private static final Logger LOG = Logger.getLogger(ConnectionFactory.class.getName());
    private static final Properties CONFIG = carregarConfig();

    private ConnectionFactory() {
    }

    private static Properties carregarConfig() {
        Properties p = new Properties();
        try (InputStream in = ConnectionFactory.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler db.properties", e);
        }
        return p;
    }

    private static String valor(String chave) {
        return System.getProperty(chave, CONFIG.getProperty(chave));
    }

    public static Connection getConnection() throws SQLException {
        String url = valor("db.url");
        LOG.finest(() -> "Abrindo conexão JDBC: " + url);
        Connection con = DriverManager.getConnection(url, valor("db.usuario"), valor("db.senha"));
        LOG.finest("Conexão aberta");
        return con;
    }
}
