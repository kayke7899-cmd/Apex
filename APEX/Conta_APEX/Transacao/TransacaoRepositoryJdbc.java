package Conta_APEX.Transacao;

import Conta_APEX.Banco.ConexaoBanco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransacaoRepositoryJdbc implements TransacaoRepository {

    private static final String SELECT_BASE = """
            SELECT id,
                   conta_id,
                   conta_destino_id,
                   categoria_id,
                   descricao,
                   valor,
                   tipo,
                   forma_pagamento,
                   parcelas,
                   data
            FROM transacoes
            """;

    @Override
    public Transacao salvar(Transacao transacao) {
        return salvarTodas(List.of(transacao)).get(0);
    }

    @Override
    public List<Transacao> salvarTodas(List<Transacao> transacoes) {
        if (transacoes == null || transacoes.isEmpty()) {
            throw new IllegalArgumentException("Lista de transações vazia");
        }

        for (Transacao transacao : transacoes) {
            if (transacao == null || transacao.getId() != null) {
                throw new IllegalArgumentException(
                        "Transação inválida na lista");
            }
        }

        String sql = """
                INSERT INTO transacoes
                    (conta_id, conta_destino_id, categoria_id, descricao,
                     valor, tipo, forma_pagamento, parcelas, data)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        List<Long> idsGerados = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar()) {
            conexao.setAutoCommit(false);

            try (PreparedStatement comando = conexao.prepareStatement(sql)) {

                for (Transacao transacao : transacoes) {
                    preencher(comando, transacao);

                    try (ResultSet resultado = comando.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalStateException(
                                    "Banco não devolveu o ID da transação");
                        }

                        idsGerados.add(resultado.getLong("id"));
                    }
                }

                conexao.commit();

            } catch (SQLException e) {
                conexao.rollback();
                throw traduzirErro(e);
            } catch (RuntimeException e) {
                conexao.rollback();
                throw e;
            } finally {
                conexao.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao salvar transação no banco", e);
        }

        for (int i = 0; i < transacoes.size(); i++) {
            transacoes.get(i).setId(idsGerados.get(i));
        }

        return transacoes;
    }

    @Override
    public Optional<Transacao> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = SELECT_BASE + "WHERE id = ?";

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
                    "Erro ao buscar transação no banco", e);
        }
    }

    @Override
    public List<Transacao> listarPorConta(Long contaId) {
        if (contaId == null) {
            return List.of();
        }

        String sql = SELECT_BASE + """
                WHERE conta_id = ?
                   OR conta_destino_id = ?
                ORDER BY data, id
                """;

        return listar(sql, contaId, contaId);
    }

    @Override
    public List<Transacao> listarPorContaEMes(
            Long contaId,
            YearMonth mes) {
        if (contaId == null || mes == null) {
            return List.of();
        }

        String sql = SELECT_BASE + """
                WHERE (conta_id = ? OR conta_destino_id = ?)
                  AND data >= ?
                  AND data < ?
                ORDER BY data, id
                """;

        return listar(
                sql,
                contaId,
                contaId,
                mes.atDay(1),
                mes.plusMonths(1).atDay(1));
    }

    private List<Transacao> listar(String sql, Object... parametros) {
        List<Transacao> transacoes = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                comando.setObject(i + 1, parametros[i]);
            }

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    transacoes.add(mapear(resultado));
                }
            }

            return transacoes;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erro ao listar transações no banco", e);
        }
    }

    private void preencher(
            PreparedStatement comando,
            Transacao transacao) throws SQLException {
        comando.setLong(1, transacao.getContaId());
        preencherLongNullable(comando, 2, transacao.getContaDestinoId());
        preencherLongNullable(comando, 3, transacao.getCategoriaId());
        comando.setString(4, transacao.getDescricao());
        comando.setBigDecimal(5, transacao.getValor());
        comando.setString(6, transacao.getTipo().name());
        comando.setString(7, transacao.getFormaPagamento().name());
        comando.setInt(8, transacao.getParcelas());
        comando.setObject(9, transacao.getData());
    }

    private void preencherLongNullable(
            PreparedStatement comando,
            int posicao,
            Long valor) throws SQLException {
        if (valor == null) {
            comando.setNull(posicao, Types.BIGINT);
        } else {
            comando.setLong(posicao, valor);
        }
    }

    private Transacao mapear(ResultSet resultado) throws SQLException {
        TipoTransacao tipo = TipoTransacao.valueOf(resultado.getString("tipo"));

        Transacao transacao;

        if (tipo == TipoTransacao.TRANSFERENCIA) {
            transacao = new Transacao(
                    resultado.getString("descricao"),
                    resultado.getBigDecimal("valor"),
                    resultado.getObject("data", java.time.LocalDate.class),
                    resultado.getLong("conta_id"),
                    lerLongNullable(resultado, "conta_destino_id"));
        } else {
            transacao = new Transacao(
                    resultado.getString("descricao"),
                    resultado.getBigDecimal("valor"),
                    tipo,
                    FormaPagamento.valueOf(
                            resultado.getString("forma_pagamento")),
                    resultado.getInt("parcelas"),
                    resultado.getObject("data", java.time.LocalDate.class),
                    resultado.getLong("conta_id"),
                    lerLongNullable(resultado, "categoria_id"));
        }

        transacao.setId(resultado.getLong("id"));
        return transacao;
    }

    private Long lerLongNullable(
            ResultSet resultado,
            String coluna) throws SQLException {
        long valor = resultado.getLong(coluna);
        return resultado.wasNull() ? null : valor;
    }

    private RuntimeException traduzirErro(SQLException e) {
        if ("23503".equals(e.getSQLState())) {
            return new IllegalArgumentException(
                    "Conta ou categoria não encontrada", e);
        }

        if ("23514".equals(e.getSQLState())) {
            return new IllegalArgumentException(
                    "Dados da transação inválidos", e);
        }

        return new IllegalStateException(
                "Erro ao salvar transação no banco", e);
    }
}