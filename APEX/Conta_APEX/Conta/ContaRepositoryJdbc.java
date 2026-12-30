
package Conta_APEX.Conta;

import Conta_APEX.Banco.ConexaoBanco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ContaRepositoryJdbc implements ContaRepository {

    private static final String SELECT_BASE = """
            SELECT contas.id,
                   contas.nome,
                   contas.saldo_inicial,
                   contas.arquivada,
                   usuarios.email AS dono_email
            FROM contas
            JOIN usuarios
                ON usuarios.id = contas.usuario_id
            """;

    @Override
    public Conta salvar(Conta conta) {
        if (conta == null) {
            throw new IllegalArgumentException("Conta é obrigatória");
        }
        if (conta.getId() != null) {
            throw new IllegalStateException("Conta já salva");
        }

        String sql = """
                INSERT INTO contas
                    (usuario_id, nome, saldo_inicial, arquivada)
                SELECT id, ?, ?, ?
                FROM usuarios
                WHERE email = ?
                RETURNING id
                """;

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, conta.getNome());
            comando.setBigDecimal(2, conta.getSaldoInicial());
            comando.setBoolean(3, conta.isArquivada());
            comando.setString(4, normalizarEmail(conta.getDonoEmail()));

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException("Usuário não encontrado");
                }

                conta.setId(resultado.getLong("id"));
                return conta;
            }

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Já existe uma conta com esse nome", e);
            }

            throw new IllegalStateException(
                    "Erro ao salvar conta no banco", e);
        }
    }

    @Override
    public Optional<Conta> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = SELECT_BASE + "WHERE contas.id = ?";

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }

                return Optional.of(mapear(resultado));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao buscar conta no banco", e);
        }
    }

    @Override
    public List<Conta> listarPorDono(String donoEmail) {
        if (donoEmail == null || donoEmail.isBlank()) {
            return List.of();
        }

        String sql = SELECT_BASE + """
                WHERE usuarios.email = ?
                  AND contas.arquivada = FALSE
                ORDER BY contas.nome
                """;

        List<Conta> contas = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, normalizarEmail(donoEmail));

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    contas.add(mapear(resultado));
                }
            }

            return contas;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao listar contas no banco", e);
        }
    }

    private Conta mapear(ResultSet resultado) throws SQLException {
        Conta conta = new Conta(
                resultado.getString("nome"),
                resultado.getBigDecimal("saldo_inicial"),
                resultado.getString("dono_email"));

        conta.setId(resultado.getLong("id"));

        if (resultado.getBoolean("arquivada")) {
            conta.arquivar();
        }

        return conta;
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}