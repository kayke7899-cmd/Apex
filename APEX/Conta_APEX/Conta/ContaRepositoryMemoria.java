package Conta_APEX.Conta;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ContaRepositoryMemoria implements ContaRepository {

    private final Map<Long, Conta> porId = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(0);

    @Override
    public Conta salvar(Conta conta) {
        if (conta == null) {
            throw new IllegalArgumentException("Conta é obrigatória");
        }
        if (conta.getId() != null) {
            throw new IllegalStateException("Conta já salva");
        }
        Long id = sequencia.incrementAndGet();
        conta.setId(id);
        porId.put(id, conta);
        return conta;
    }

    @Override
    public Optional<Conta> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(porId.get(id));
    }

    @Override
    public List<Conta> listarPorDono(String donoEmail) {
        if (donoEmail == null) {
            return List.of();
        }
        String email = donoEmail.trim().toLowerCase();
        return porId.values().stream()
                .filter(conta -> conta.getDonoEmail().equals(email))
                .filter(conta -> !conta.isArquivada())
                .sorted(Comparator.comparing(Conta::getNome))
                .toList();
    }
}