package Conta_APEX.Usuario;

import java.util.Optional;

public interface UsuarioRepository {

    void salvar(Usuario usuario);
    void atualizar(Usuario usuario, String emailAntigo);

    Optional<Usuario> buscarPorEmail(String email);

    Optional<Usuario> buscarPorCpf(String cpf);

}
