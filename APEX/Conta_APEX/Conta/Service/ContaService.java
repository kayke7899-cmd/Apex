package Conta_APEX.Conta.Service;

import Conta_APEX.Conta.Conta;
import Conta_APEX.Conta.ContaRepository;

import java.math.BigDecimal;
import java.util.List;

public class ContaService {

    private final ContaRepository repository;

    public ContaService(ContaRepository repository) {
        this.repository = repository;
    }

    public Conta criarConta(String nome, BigDecimal saldoInicial, String donoEmail) {
        Conta conta = new Conta(nome, saldoInicial, donoEmail);

        boolean jaExiste = repository.listarPorDono(donoEmail).stream()
                .anyMatch(existente -> existente.getNome().equalsIgnoreCase(conta.getNome()));
        if (jaExiste) {
            throw new IllegalArgumentException("Já existe uma conta com esse nome");
        }

        return repository.salvar(conta);
    }

    public List<Conta> listarContas(String donoEmail) {
        return repository.listarPorDono(donoEmail);
    }

    public void arquivarConta(Long id, String donoEmail) {
        Conta conta = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

        if (!conta.getDonoEmail().equalsIgnoreCase(donoEmail)) {
            throw new IllegalArgumentException("Conta não encontrada");
        }
        if (conta.isArquivada()) {
            throw new IllegalStateException("Conta já arquivada");
        }

        conta.arquivar();
    }
}