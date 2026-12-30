package Conta_APEX.Banco;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexaoBanco {

    private static final String URL_PADRAO =
            "jdbc:postgresql://localhost:5432/apex";

    private static final String USUARIO_PADRAO = "kayke";

    private ConexaoBanco() {
    }

    public static Connection conectar() throws SQLException {
        String url = System.getenv()
                .getOrDefault("APEX_DB_URL", URL_PADRAO);

        String usuario = System.getenv()
                .getOrDefault("APEX_DB_USER", USUARIO_PADRAO);

        String senha = System.getenv("APEX_DB_PASSWORD");

        if (senha == null || senha.isBlank()) {
            throw new IllegalStateException(
                    "Defina a variável de ambiente APEX_DB_PASSWORD"
            );
        }

        return DriverManager.getConnection(url, usuario, senha);
    }
}