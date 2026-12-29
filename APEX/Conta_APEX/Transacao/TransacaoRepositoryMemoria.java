package Conta_APEX.Transacao;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class TransacaoRepositoryMemoria implements TransacaoRepository {

    private final Map<Long, Transacao> porId = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(0);

    @Override
    public Transacao salvar(Transacao transacao) {
        if (transacao == null) {
            throw new IllegalArgumentException("Transação é obrigatória");
        }
        if (transacao.getId() != null) {
            throw new IllegalStateException("Transação já salva");
        }

        Long id = sequencia.incrementAndGet();
        transacao.setId(id);
        porId.put(id, transacao);
        return transacao;
    }

    @Override
    public List<Transacao> salvarTodas(List<Transacao> transacoes) {
        if (transacoes == null || transacoes.isEmpty()) {
            throw new IllegalArgumentException("Lista de transações vazia");
        }
        for (Transacao transacao : transacoes) {
            if (transacao == null || transacao.getId() != null) {
                throw new IllegalArgumentException("Transação inválida na lista");
            }
        }

        List<Transacao> salvas = new ArrayList<>();
        for (Transacao transacao : transacoes) {
            salvas.add(salvar(transacao));
        }
        return salvas;
    }

    @Override
    public Optional<Transacao> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(porId.get(id));
    }

    @Override
    public List<Transacao> listarPorConta(Long contaId) {
        if (contaId == null) {
            return List.of();
        }
        return porId.values().stream()
                .filter(transacao -> contaId.equals(transacao.getContaId())
                        || contaId.equals(transacao.getContaDestinoId()))
                .sorted(Comparator.comparing(Transacao::getData)
                        .thenComparing(Transacao::getId))
                .toList();
    }

    @Override
    public List<Transacao> listarPorContaEMes(Long contaId, YearMonth mes) {
        if (contaId == null || mes == null) {
            return List.of();
        }
        return porId.values().stream()
                .filter(transacao -> contaId.equals(transacao.getContaId())
                        || contaId.equals(transacao.getContaDestinoId()))
                .filter(transacao -> YearMonth.from(transacao.getData()).equals(mes))
                .sorted(Comparator.comparing(Transacao::getData)
                        .thenComparing(Transacao::getId))
                .toList();
    }
}