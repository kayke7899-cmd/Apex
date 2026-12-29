package Conta_APEX.Transacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transacao {

    private Long id;
    private final String descricao;
    private final BigDecimal valor;
    private final TipoTransacao tipo;
    private final FormaPagamento formaPagamento;
    private final int parcelas;
    private final LocalDate data;
    private final Long contaId;
    private final Long contaDestinoId;
    private final Long categoriaId;

    public Transacao(String descricao, BigDecimal valor, TipoTransacao tipo,
            FormaPagamento formaPagamento, int parcelas, LocalDate data,
            Long contaId, Long categoriaId) {

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição é obrigatória");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
        if (tipo == null || formaPagamento == null || data == null
                || contaId == null || categoriaId == null) {
            throw new IllegalArgumentException("Dados da transação incompletos");
        }
        if (tipo == TipoTransacao.TRANSFERENCIA) {
            throw new IllegalArgumentException("Use o construtor de transferência");
        }
        if (parcelas < 1 || parcelas > 12) {
            throw new IllegalArgumentException("Parcelas deve ser entre 1 e 12");
        }
        if (formaPagamento != FormaPagamento.CREDITO && parcelas != 1) {
            throw new IllegalArgumentException("Só crédito pode parcelar");
        }
        if (tipo == TipoTransacao.RECEITA && formaPagamento == FormaPagamento.CREDITO) {
            throw new IllegalArgumentException("Receita não pode ser no crédito");
        }

        this.descricao = descricao.trim();
        this.valor = valor;
        this.tipo = tipo;
        this.formaPagamento = formaPagamento;
        this.parcelas = parcelas;
        this.data = data;
        this.contaId = contaId;
        this.contaDestinoId = null;
        this.categoriaId = categoriaId;
    }

    public Transacao(String descricao, BigDecimal valor, LocalDate data,
            Long contaOrigemId, Long contaDestinoId) {

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição é obrigatória");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
        if (data == null || contaOrigemId == null || contaDestinoId == null) {
            throw new IllegalArgumentException("Dados da transferência incompletos");
        }
        if (contaOrigemId.equals(contaDestinoId)) {
            throw new IllegalArgumentException("Conta de origem e destino devem ser diferentes");
        }

        this.descricao = descricao.trim();
        this.valor = valor;
        this.tipo = TipoTransacao.TRANSFERENCIA;
        this.formaPagamento = FormaPagamento.PIX;
        this.parcelas = 1;
        this.data = data;
        this.contaId = contaOrigemId;
        this.contaDestinoId = contaDestinoId;
        this.categoriaId = null;
    }

    public void setId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }
        if (this.id != null) {
            throw new IllegalStateException("ID já definido");
        }
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public TipoTransacao getTipo() {
        return tipo;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public int getParcelas() {
        return parcelas;
    }

    public LocalDate getData() {
        return data;
    }

    public Long getContaId() {
        return contaId;
    }

    public Long getContaDestinoId() {
        return contaDestinoId;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }
}