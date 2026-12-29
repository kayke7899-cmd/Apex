package Conta_APEX.Usuario;

public class Usuario {
    private String nome;
    private int idade;
    private String email;
    private final String cpf;
    private final String cpfResponsavel;
    private String telefone;
    private String senhaHash;

    public Usuario(String nome, int idade, String email, String cpf, String telefone,
            String cpfResponsavel, String senhaHash) {
        setNome(nome);
        this.idade = validarIdade(idade);
        setEmail(email);
        this.cpf = validarCpf(cpf);
        setTelefone(telefone);

        if (idade < 18) {
            if (cpfResponsavel == null || cpfResponsavel.isBlank()) {
                throw new IllegalArgumentException("Menor de idade");
            }

            String cpfResponsavelLimpo = validarCpf(cpfResponsavel);
            if (cpfResponsavelLimpo.equals(this.cpf)) {
                throw new IllegalArgumentException("O responsável não pode ser o próprio usuário");
            }
            this.cpfResponsavel = cpfResponsavelLimpo;
        } else {
            this.cpfResponsavel = null;
        }

        if (senhaHash == null || senhaHash.isBlank()) {
            throw new IllegalArgumentException("Senha obrigatoria");
        }
        this.senhaHash = senhaHash;
    }

    public String getNome() {
        return nome;
    }

    public int getIdade() {
        return idade;
    }

    public String getEmail() {
        return email;
    }

    public String getCpf() {
        return cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public boolean isSupervisionado() {
        return cpfResponsavel != null;
    }

    public String getCpfResponsavel() {
        return cpfResponsavel;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    private static int validarIdade(int idade) {
        if (idade < 15 || idade > 130) {
            throw new IllegalArgumentException("Idade inválida");
        }
        return idade;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatorio");

        }
        this.nome = nome.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email é obrigatório");
        }
        String emailLimpo = email.trim().toLowerCase();
        if (!emailLimpo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Email inválido");
        }
        this.email = emailLimpo;

    }

    private static String validarCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF invalido");
        }
        String cpfLimpo = cpf.replaceAll("\\D", "");
        if (cpfLimpo.length() != 11) {
            throw new IllegalArgumentException("CPF tem que ter 11 digitos");
        }
        if (cpfLimpo.chars().distinct().count() == 1) {
            throw new IllegalArgumentException("CPF inválido ");
        }
        return cpfLimpo;
    }

    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("Telefone é obrigatório");
        }
        this.telefone = telefone.trim();
    }

    public void alterarSenhaHash(String novoSenhaHash) {
    if (novoSenhaHash == null || novoSenhaHash.isBlank()) {
        throw new IllegalArgumentException("Senha é obrigatória");
    }
    this.senhaHash = novoSenhaHash;
}
}
