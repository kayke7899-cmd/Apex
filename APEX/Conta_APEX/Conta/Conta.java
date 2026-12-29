package Conta_APEX.Conta;

import java.math.BigDecimal;

public class Conta {

    private Long id;
    private String nome;
    private final BigDecimal saldoInicial;
    private final String donoEmail;
    private boolean arquivada;

    public Conta(String nome, BigDecimal saldoInicial, String donoEmail) {
        if (saldoInicial == null || saldoInicial.signum() < 0) {
            throw new IllegalArgumentException("Saldo inicial não pode ser negativo");
        }
        if (donoEmail == null || donoEmail.isBlank()) {
            throw new IllegalArgumentException("Dono da conta é obrigatório");
        }
        setNome(nome);
        this.saldoInicial = saldoInicial;
        this.donoEmail = donoEmail.trim().toLowerCase();
        this.arquivada = false;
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

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da conta é obrigatório");
        }
        this.nome = nome.trim();
    }

    public void arquivar() {
        this.arquivada = true;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public String getDonoEmail() {
        return donoEmail;
    }

    public boolean isArquivada() {
        return arquivada;
    }
}