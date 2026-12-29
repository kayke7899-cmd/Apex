package Conta_APEX.Categoria.Service;

import Conta_APEX.Categoria.Categoria;
import Conta_APEX.Categoria.CategoriaRepository;
import Conta_APEX.Categoria.TipoCategoria;

import java.util.List;

public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public Categoria criarCategoria(String nome, TipoCategoria tipo, String donoEmail) {
        Categoria categoria = new Categoria(nome, tipo, donoEmail);

        boolean jaExiste = repository.listarPorDonoETipo(donoEmail, tipo).stream()
                .anyMatch(existente -> existente.getNome().equalsIgnoreCase(categoria.getNome()));
        if (jaExiste) {
            throw new IllegalArgumentException("Já existe uma categoria com esse nome");
        }

        return repository.salvar(categoria);
    }

    public List<Categoria> listarCategorias(String donoEmail) {
        return repository.listarPorDono(donoEmail);
    }

    public List<Categoria> listarPorTipo(String donoEmail, TipoCategoria tipo) {
        return repository.listarPorDonoETipo(donoEmail, tipo);
    }

    public void arquivarCategoria(Long id, String donoEmail) {
        Categoria categoria = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada"));

        if (!categoria.getDonoEmail().equalsIgnoreCase(donoEmail)) {
            throw new IllegalArgumentException("Categoria não encontrada");
        }
        if (categoria.isArquivada()) {
            throw new IllegalStateException("Categoria já arquivada");
        }

        categoria.arquivar();
    }
}