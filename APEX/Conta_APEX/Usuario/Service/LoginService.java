package Conta_APEX.Usuario.Service;

import Conta_APEX.Usuario.SenhaEncoder;
import Conta_APEX.Usuario.Usuario;
import Conta_APEX.Usuario.UsuarioRepository;

public class LoginService {
    private final UsuarioRepository repository;
    private final SenhaEncoder senhaEncoder;

    public LoginService(UsuarioRepository repository, SenhaEncoder senhaEncoder) {
        this.repository = repository;
        this.senhaEncoder = senhaEncoder;
    }

    public Usuario login(String email, String senha) {
        if (email == null || senha == null) {
            throw new IllegalArgumentException("Email ou senha ínvalidos");
        }

        Usuario usuario = repository.buscarPorEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email ou senha inválidos"));

        if (!senhaEncoder.conferir(senha, usuario.getSenhaHash())) {
            throw new IllegalArgumentException("Email ou senha inválidos");
        }
        return usuario;
    }
}
