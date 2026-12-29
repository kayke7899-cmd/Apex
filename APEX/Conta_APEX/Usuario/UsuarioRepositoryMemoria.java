package Conta_APEX.Usuario;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UsuarioRepositoryMemoria implements UsuarioRepository {
    private final Map<String, Usuario> porEmail = new HashMap<>();
    private final Map<String, Usuario> porCpf = new HashMap<>();

    public void salvar(Usuario usuario) {
        String email = normalizarEmail(usuario.getEmail());
        String cpf = normalizarCpf(usuario.getCpf());

        if (porEmail.containsKey(email) || porCpf.containsKey(cpf)) {
            throw new IllegalArgumentException("Usuario já cadastrado ");
        }
        porEmail.put(email, usuario);
        porCpf.put(cpf, usuario);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(porEmail.get(normalizarEmail(email)));
    }

    @Override
    public Optional<Usuario> buscarPorCpf(String cpf) {
        if (cpf == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(porCpf.get(normalizarCpf(cpf)));
    }

    @Override
    public void atualizar(Usuario usuario, String emailAntigo) {
        if (usuario == null || emailAntigo == null) {
            throw new IllegalArgumentException("Dados inválidos");
        }
        String antigo = normalizarEmail(emailAntigo);
        String novo = normalizarEmail(usuario.getEmail());

        Usuario existente = porEmail.get(novo);
        if (existente != null && existente != usuario) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        porEmail.remove(antigo);
        porEmail.put(novo, usuario);
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    private static String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }

}
