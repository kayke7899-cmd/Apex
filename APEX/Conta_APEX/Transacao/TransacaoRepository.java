package Conta_APEX.Transacao;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface TransacaoRepository {
    Transacao salvar(Transacao transacao);

    List<Transacao> salvarTodas(List<Transacao> transacoes);

    Optional<Transacao> buscarPorId(Long id);

    List<Transacao> listarPorConta(Long contaId);

    List<Transacao> listarPorContaEMes(Long contaId, YearMonth mes);
}