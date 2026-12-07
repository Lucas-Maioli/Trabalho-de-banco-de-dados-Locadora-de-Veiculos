package br.ufes.locadora.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBD {
    private static final String URL = "jdbc:mysql://localhost:3306/locadora_veiculo?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USUARIO = System.getenv().getOrDefault("DB_USUARIO", "root");
    private static final String SENHA = System.getenv().getOrDefault("DB_SENHA", "");

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}