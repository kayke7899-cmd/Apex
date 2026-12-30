package Conta_APEX.Usuario.Service;

import Conta_APEX.Usuario.SenhaEncoder;
import Conta_APEX.Usuario.Usuario;
import Conta_APEX.Usuario.UsuarioRepository;

public class PerfilUsuarioService {

    private final UsuarioRepository repository;
    private final SenhaEncoder senhaEncoder;

    public PerfilUsuarioService(
            UsuarioRepository repository,
            SenhaEncoder senhaEncoder) {
        this.repository = repository;
        this.senhaEncoder = senhaEncoder;
    }

    public Usuario editarDados(
            String emailAtual,
            String novoNome,
            String novoEmail,
            String novoTelefone) {
        Usuario usuario = repository.buscarPorEmail(emailAtual)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        boolean emailMudou = novoEmail != null
                && !novoEmail.trim().equalsIgnoreCase(usuario.getEmail());

        if (emailMudou
                && repository.buscarPorEmail(novoEmail).isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        usuario.setNome(novoNome);
        usuario.setTelefone(novoTelefone);
        usuario.setEmail(novoEmail);

        repository.atualizar(usuario, emailAtual);

        return usuario;
    }

    public void trocarSenha(
            String email,
            String senhaAtual,
            String novaSenha,
            String confirmacaoNovaSenha) {
        Usuario usuario = repository.buscarPorEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        if (!senhaEncoder.conferir(senhaAtual, usuario.getSenhaHash())) {
            throw new IllegalArgumentException("Senha atual incorreta");
        }

        if (novaSenha == null || novaSenha.length() < 8) {
            throw new IllegalArgumentException(
                    "Senha deve ter no mínimo 8 caracteres");
        }

        if (!novaSenha.equals(confirmacaoNovaSenha)) {
            throw new IllegalArgumentException("As senhas não conferem");
        }

        if (senhaEncoder.conferir(novaSenha, usuario.getSenhaHash())) {
            throw new IllegalArgumentException(
                    "Nova senha deve ser diferente da atual");
        }

        usuario.alterarSenhaHash(senhaEncoder.gerarHash(novaSenha));
        repository.atualizar(usuario, email);
    }
}