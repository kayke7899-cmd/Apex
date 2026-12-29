package Conta_APEX.Categoria;

public class Categoria {

    private Long id;
    private String nome;
    private final TipoCategoria tipo;
    private final String donoEmail;
    private boolean arquivada;

    public Categoria(String nome, TipoCategoria tipo, String donoEmail) {
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo da categoria é obrigatório");
        }
        if (donoEmail == null || donoEmail.isBlank()) {
            throw new IllegalArgumentException("Dono da categoria é obrigatório");
        }
        setNome(nome);
        this.tipo = tipo;
        this.donoEmail = donoEmail.trim().toLowerCase();
        this.arquivada = false;
    }

    public void setId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }
        if (this.id != null) {
            throw new IllegalStateException("ID já definido");
        }
        this.id = id;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da categoria é obrigatório");
        }
        this.nome = nome.trim();
    }

    public void arquivar() {
        this.arquivada = true;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public TipoCategoria getTipo() { return tipo; }
    public String getDonoEmail() { return donoEmail; }
    public boolean isArquivada() { return arquivada; }
}