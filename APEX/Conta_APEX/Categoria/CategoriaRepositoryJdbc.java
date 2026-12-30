
package Conta_APEX.Categoria;

import Conta_APEX.Banco.ConexaoBanco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class CategoriaRepositoryJdbc implements CategoriaRepository {

    private static final String SELECT_BASE = """
            SELECT categorias.id,
                   categorias.nome,
                   categorias.tipo,
                   categorias.arquivada,
                   usuarios.email AS dono_email
            FROM categorias
            JOIN usuarios
                ON usuarios.id = categorias.usuario_id
            """;

    @Override
    public Categoria salvar(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("Categoria é obrigatória");
        }
        if (categoria.getId() != null) {
            throw new IllegalStateException("Categoria já salva");
        }

        String sql = """
                INSERT INTO categorias
                    (usuario_id, nome, tipo, arquivada)
                SELECT id, ?, ?, ?
                FROM usuarios
                WHERE email = ?
                RETURNING id
                """;

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, categoria.getNome());
            comando.setString(2, categoria.getTipo().name());
            comando.setBoolean(3, categoria.isArquivada());
            comando.setString(4, normalizarEmail(categoria.getDonoEmail()));

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException("Usuário não encontrado");
                }

                categoria.setId(resultado.getLong("id"));
                return categoria;
            }

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Já existe uma categoria com esse nome", e);
            }

            throw new IllegalStateException(
                    "Erro ao salvar categoria no banco", e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = SELECT_BASE + "WHERE categorias.id = ?";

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
                    "Erro ao buscar categoria no banco", e);
        }
    }

    @Override
    public List<Categoria> listarPorDono(String donoEmail) {
        if (donoEmail == null || donoEmail.isBlank()) {
            return List.of();
        }

        String sql = SELECT_BASE + """
                WHERE usuarios.email = ?
                  AND categorias.arquivada = FALSE
                ORDER BY categorias.nome
                """;

        return listar(sql, donoEmail, null);
    }

    @Override
    public List<Categoria> listarPorDonoETipo(
            String donoEmail,
            TipoCategoria tipo) {
        if (donoEmail == null || donoEmail.isBlank() || tipo == null) {
            return List.of();
        }

        String sql = SELECT_BASE + """
                WHERE usuarios.email = ?
                  AND categorias.tipo = ?
                  AND categorias.arquivada = FALSE
                ORDER BY categorias.nome
                """;

        return listar(sql, donoEmail, tipo);
    }

    private List<Categoria> listar(
            String sql,
            String donoEmail,
            TipoCategoria tipo) {
        List<Categoria> categorias = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, normalizarEmail(donoEmail));

            if (tipo != null) {
                comando.setString(2, tipo.name());
            }

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    categorias.add(mapear(resultado));
                }
            }

            return categorias;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao listar categorias no banco", e);
        }
    }

    private Categoria mapear(ResultSet resultado) throws SQLException {
        Categoria categoria = new Categoria(
                resultado.getString("nome"),
                TipoCategoria.valueOf(resultado.getString("tipo")),
                resultado.getString("dono_email"));

        categoria.setId(resultado.getLong("id"));

        if (resultado.getBoolean("arquivada")) {
            categoria.arquivar();
        }

        return categoria;
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}