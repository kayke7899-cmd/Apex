package Conta_APEX.Transacao.Service;

import Conta_APEX.Categoria.Categoria;
import Conta_APEX.Categoria.CategoriaRepository;
import Conta_APEX.Categoria.TipoCategoria;
import Conta_APEX.Conta.Conta;
import Conta_APEX.Conta.ContaRepository;
import Conta_APEX.Transacao.FormaPagamento;
import Conta_APEX.Transacao.RelatorioMensal;
import Conta_APEX.Transacao.TipoTransacao;
import Conta_APEX.Transacao.Transacao;
import Conta_APEX.Transacao.TransacaoRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TransacaoService {

    private final TransacaoRepository repository;
    private final ContaRepository contaRepository;
    private final CategoriaRepository categoriaRepository;

    public TransacaoService(TransacaoRepository repository,
            ContaRepository contaRepository,
            CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.contaRepository = contaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public Transacao registrarEntrada(String donoEmail, String descricao, BigDecimal valor,
            FormaPagamento formaPagamento, LocalDate data,
            Long contaId, Long categoriaId) {
        validarContaECategoria(donoEmail, contaId, categoriaId, TipoTransacao.RECEITA);

        Transacao transacao = new Transacao(descricao, valor, TipoTransacao.RECEITA,
                formaPagamento, 1, data, contaId, categoriaId);
        return repository.salvar(transacao);
    }

    public List<Transacao> registrarSaida(String donoEmail, String descricao, BigDecimal valor,
            FormaPagamento formaPagamento, int parcelas,
            LocalDate data, Long contaId, Long categoriaId) {
        validarContaECategoria(donoEmail, contaId, categoriaId, TipoTransacao.DESPESA);

        if (formaPagamento != FormaPagamento.CREDITO || parcelas == 1) {
            Transacao transacao = new Transacao(descricao, valor, TipoTransacao.DESPESA,
                    formaPagamento, parcelas, data, contaId, categoriaId);
            return List.of(repository.salvar(transacao));
        }

        BigDecimal valorBase = valor.divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.DOWN);
        if (valorBase.signum() == 0) {
            throw new IllegalArgumentException("Valor muito baixo para parcelar em " + parcelas + "x");
        }
        BigDecimal resto = valor.subtract(valorBase.multiply(BigDecimal.valueOf(parcelas)));

        List<Transacao> parcelasGeradas = new ArrayList<>();
        for (int i = 1; i <= parcelas; i++) {
            BigDecimal valorParcela = (i == 1) ? valorBase.add(resto) : valorBase;
            String descricaoParcela = descricao + " (" + i + "/" + parcelas + ")";
            LocalDate dataParcela = data.plusMonths(i);

            parcelasGeradas.add(new Transacao(descricaoParcela, valorParcela,
                    TipoTransacao.DESPESA, FormaPagamento.CREDITO, parcelas,
                    dataParcela, contaId, categoriaId));
        }
        return repository.salvarTodas(parcelasGeradas);
    }

    public Transacao transferir(String donoEmail, String descricao, BigDecimal valor,
            LocalDate data, Long contaOrigemId, Long contaDestinoId) {
        validarConta(donoEmail, contaOrigemId);
        validarConta(donoEmail, contaDestinoId);

        if (contaOrigemId.equals(contaDestinoId)) {
            throw new IllegalArgumentException("Conta de origem e destino devem ser diferentes");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
        if (calcularSaldoAte(donoEmail, contaOrigemId, data).compareTo(valor) < 0) {
            throw new IllegalStateException("Saldo insuficiente na conta de origem");
        }

        Transacao transacao = new Transacao(descricao, valor, data, contaOrigemId, contaDestinoId);
        return repository.salvar(transacao);
    }

    public List<Transacao> pesquisarPorMes(String donoEmail, Long contaId, YearMonth mes) {
        validarConta(donoEmail, contaId);
        return repository.listarPorContaEMes(contaId, mes);
    }

    public BigDecimal calcularSaldo(String donoEmail, Long contaId) {
        return calcularSaldoAte(donoEmail, contaId, LocalDate.now());
    }

    public BigDecimal calcularSaldoAte(String donoEmail, Long contaId, LocalDate dataLimite) {
        Conta conta = validarConta(donoEmail, contaId);

        BigDecimal saldo = conta.getSaldoInicial();
        for (Transacao transacao : repository.listarPorConta(contaId)) {
            if (!transacao.getData().isAfter(dataLimite)) {
                saldo = saldo.add(valorComSinal(transacao, contaId));
            }
        }
        return saldo;
    }

    public BigDecimal calcularDespesasFuturas(String donoEmail, Long contaId) {
        validarConta(donoEmail, contaId);

        BigDecimal total = BigDecimal.ZERO;
        for (Transacao transacao : repository.listarPorConta(contaId)) {
            if (transacao.getTipo() == TipoTransacao.DESPESA
                    && transacao.getData().isAfter(LocalDate.now())) {
                total = total.add(transacao.getValor());
            }
        }
        return total;
    }

    public BigDecimal calcularSaldoProjetado(String donoEmail, Long contaId) {
        Conta conta = validarConta(donoEmail, contaId);

        BigDecimal saldo = conta.getSaldoInicial();
        for (Transacao transacao : repository.listarPorConta(contaId)) {
            saldo = saldo.add(valorComSinal(transacao, contaId));
        }
        return saldo;
    }

    public RelatorioMensal gerarRelatorioMensal(String donoEmail, Long contaId, YearMonth mes) {
        List<Transacao> transacoes = pesquisarPorMes(donoEmail, contaId, mes);

        BigDecimal totalReceitas = BigDecimal.ZERO;
        BigDecimal totalDespesas = BigDecimal.ZERO;
        Map<String, BigDecimal> gastosPorCategoria = new HashMap<>();

        for (Transacao transacao : transacoes) {
            if (transacao.getTipo() == TipoTransacao.RECEITA) {
                totalReceitas = totalReceitas.add(transacao.getValor());
            } else if (transacao.getTipo() == TipoTransacao.DESPESA) {
                totalDespesas = totalDespesas.add(transacao.getValor());

                String nomeCategoria = categoriaRepository.buscarPorId(transacao.getCategoriaId())
                        .map(Categoria::getNome)
                        .orElse("Sem categoria");
                gastosPorCategoria.merge(nomeCategoria, transacao.getValor(), BigDecimal::add);
            }
        }

        Map<String, BigDecimal> gastosOrdenados = gastosPorCategoria.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new));

        return new RelatorioMensal(mes, totalReceitas, totalDespesas, gastosOrdenados);
    }

    private BigDecimal valorComSinal(Transacao transacao, Long contaId) {
        if (transacao.getTipo() == TipoTransacao.RECEITA) {
            return transacao.getValor();
        }
        if (transacao.getTipo() == TipoTransacao.DESPESA) {
            return transacao.getValor().negate();
        }
        // TRANSFERENCIA: sai da origem, entra no destino
        if (contaId.equals(transacao.getContaId())) {
            return transacao.getValor().negate();
        }
        return transacao.getValor();
    }

    private void validarContaECategoria(String donoEmail, Long contaId,
            Long categoriaId, TipoTransacao tipo) {
        validarConta(donoEmail, contaId);
        validarCategoria(donoEmail, categoriaId, tipo);
    }

    private Conta validarConta(String donoEmail, Long contaId) {
        Conta conta = contaRepository.buscarPorId(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

        if (!conta.getDonoEmail().equalsIgnoreCase(donoEmail)) {
            throw new IllegalArgumentException("Conta não encontrada");
        }
        if (conta.isArquivada()) {
            throw new IllegalStateException("Conta arquivada não recebe lançamentos");
        }
        return conta;
    }

    private Categoria validarCategoria(String donoEmail, Long categoriaId, TipoTransacao tipo) {
        Categoria categoria = categoriaRepository.buscarPorId(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));

        if (!categoria.getDonoEmail().equalsIgnoreCase(donoEmail)) {
            throw new IllegalArgumentException("Categoria não encontrada");
        }
        if (categoria.isArquivada()) {
            throw new IllegalStateException("Categoria arquivada não recebe lançamentos");
        }

        TipoCategoria tipoEsperado = (tipo == TipoTransacao.RECEITA)
                ? TipoCategoria.RECEITA
                : TipoCategoria.DESPESA;
        if (categoria.getTipo() != tipoEsperado) {
            throw new IllegalArgumentException("Categoria não combina com o tipo do lançamento");
        }
        return categoria;
    }
}