package Conta_APEX.Usuario.Service;

import Conta_APEX.Usuario.SenhaEncoder;
import Conta_APEX.Usuario.Usuario;
import Conta_APEX.Usuario.UsuarioRepository;

public class CadastroUsuarioService {
    private final UsuarioRepository repository;
    private final SenhaEncoder senhaEncoder;

    public CadastroUsuarioService(UsuarioRepository repository, SenhaEncoder senhaEncoder) {
        this.repository = repository;
        this.senhaEncoder = senhaEncoder;
    }

    public Usuario cadastrar(String nome, int idade, String email, String cpf, String telefone, String cpfResponsavel,String senha, String confirmacaoSenha) {
          
        if (senha == null || senha.length() <8) {
            throw new IllegalArgumentException("Senha deve ter 8 caractere");
        }
        if (!senha.equals(confirmacaoSenha)) {
            throw new IllegalArgumentException("Senhas nao são iguais");
        }

        if (repository.buscarPorEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado");
        }
        
        if (repository.buscarPorCpf(cpf).isPresent()) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }
        
        String senhaHash = senhaEncoder.gerarHash(senha);

          Usuario usuario = new Usuario(nome, idade, email, cpf, telefone, cpfResponsavel, senhaHash);
        repository.salvar(usuario);
        return usuario;  
    }

}
