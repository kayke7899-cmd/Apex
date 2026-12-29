package Conta_APEX.Usuario;

public interface SenhaEncoder {
    String gerarHash(String senha);
    boolean conferir(String senha, String senhaHash);
}
