package Conta_APEX.Categoria;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class CategoriaRepositoryMemoria implements CategoriaRepository {

    private final Map<Long, Categoria> porId = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(0);

    @Override
    public Categoria salvar(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("Categoria é obrigatória");
        }
        if (categoria.getId() != null) {
            throw new IllegalStateException("Categoria já salva");
        }
        Long id = sequencia.incrementAndGet();
        categoria.setId(id);
        porId.put(id, categoria);
        return categoria;
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(porId.get(id));
    }

    @Override
    public List<Categoria> listarPorDono(String donoEmail) {
        if (donoEmail == null) {
            return List.of();
        }
        String email = donoEmail.trim().toLowerCase();
        return porId.values().stream()
                .filter(categoria -> categoria.getDonoEmail().equals(email))
                .filter(categoria -> !categoria.isArquivada())
                .sorted(Comparator.comparing(Categoria::getNome))
                .toList();
    }

    @Override
    public List<Categoria> listarPorDonoETipo(String donoEmail, TipoCategoria tipo) {
        if (donoEmail == null || tipo == null) {
            return List.of();
        }
        String email = donoEmail.trim().toLowerCase();
        return porId.values().stream()
                .filter(categoria -> categoria.getDonoEmail().equals(email))
                .filter(categoria -> categoria.getTipo() == tipo)
                .filter(categoria -> !categoria.isArquivada())
                .sorted(Comparator.comparing(Categoria::getNome))
                .toList();
    }
}