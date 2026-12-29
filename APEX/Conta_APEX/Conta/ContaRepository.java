package Conta_APEX.Conta;

import java.util.List;
import java.util.Optional;

public interface ContaRepository {
    Conta salvar(Conta conta);
    Optional<Conta> buscarPorId(Long id);
    List<Conta> listarPorDono(String donoEmail);
}