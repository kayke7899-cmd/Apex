package Conta_APEX.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository {
    Categoria salvar(Categoria categoria);
    Optional<Categoria> buscarPorId(Long id);
    List<Categoria> listarPorDono(String donoEmail);
    List<Categoria> listarPorDonoETipo(String donoEmail, TipoCategoria tipo);
}