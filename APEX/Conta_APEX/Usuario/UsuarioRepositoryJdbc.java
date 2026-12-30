package Conta_APEX.Usuario;

import Conta_APEX.Banco.ConexaoBanco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

public class UsuarioRepositoryJdbc implements UsuarioRepository {

    @Override
    public void salvar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário inválido");
        }

        String sql = """
                INSERT INTO usuarios
                    (nome, email, cpf, cpf_responsavel, idade, telefone, senha_hash)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, usuario.getNome());
            comando.setString(2, usuario.getEmail());
            comando.setString(3, usuario.getCpf());
            comando.setString(4, usuario.getCpfResponsavel());
            comando.setInt(5, usuario.getIdade());
            comando.setString(6, usuario.getTelefone());
            comando.setString(7, usuario.getSenhaHash());

            comando.executeUpdate();

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Usuário já cadastrado", e);
            }

            throw new IllegalStateException(
                    "Erro ao salvar usuário no banco", e);
        }
    }

    @Override
    public void atualizar(Usuario usuario, String emailAntigo) {
        if (usuario == null || emailAntigo == null) {
            throw new IllegalArgumentException("Dados inválidos");
        }

        String sql = """
                UPDATE usuarios
                SET nome = ?,
                    email = ?,
                    telefone = ?,
                    senha_hash = ?
                WHERE email = ?
                """;

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, usuario.getNome());
            comando.setString(2, usuario.getEmail());
            comando.setString(3, usuario.getTelefone());
            comando.setString(4, usuario.getSenhaHash());
            comando.setString(5, normalizarEmail(emailAntigo));

            int linhasAlteradas = comando.executeUpdate();

            if (linhasAlteradas == 0) {
                throw new IllegalArgumentException("Usuário não encontrado");
            }

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Email já cadastrado", e);
            }

            throw new IllegalStateException(
                    "Erro ao atualizar usuário no banco", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }

        String sql = """
                SELECT nome, idade, email, cpf, telefone,
                       cpf_responsavel, senha_hash
                FROM usuarios
                WHERE email = ?
                """;

        return buscar(sql, normalizarEmail(email));
    }

    @Override
    public Optional<Usuario> buscarPorCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return Optional.empty();
        }

        String sql = """
                SELECT nome, idade, email, cpf, telefone,
                       cpf_responsavel, senha_hash
                FROM usuarios
                WHERE cpf = ?
                """;

        return buscar(sql, normalizarCpf(cpf));
    }

    private Optional<Usuario> buscar(String sql, String valor) {
        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, valor);

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }

                return Optional.of(mapear(resultado));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao buscar usuário no banco", e);
        }
    }

    private Usuario mapear(ResultSet resultado) throws SQLException {
        return new Usuario(
                resultado.getString("nome"),
                resultado.getInt("idade"),
                resultado.getString("email"),
                resultado.getString("cpf"),
                resultado.getString("telefone"),
                resultado.getString("cpf_responsavel"),
                resultado.getString("senha_hash"));
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }
}