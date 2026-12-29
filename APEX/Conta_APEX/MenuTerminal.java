package Conta_APEX;

import Conta_APEX.Categoria.Categoria;
import Conta_APEX.Categoria.TipoCategoria;
import Conta_APEX.Categoria.Service.CategoriaService;
import Conta_APEX.Conta.Conta;
import Conta_APEX.Conta.Service.ContaService;
import Conta_APEX.Transacao.FormaPagamento;
import Conta_APEX.Transacao.RelatorioMensal;
import Conta_APEX.Transacao.Service.TransacaoService;
import Conta_APEX.Transacao.Transacao;
import Conta_APEX.Usuario.Service.CadastroUsuarioService;
import Conta_APEX.Usuario.Service.LoginService;
import Conta_APEX.Usuario.Service.PerfilUsuarioService;
import Conta_APEX.Usuario.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class MenuTerminal {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter.ofPattern("MM/yyyy");

    private final CadastroUsuarioService cadastroService;
    private final LoginService loginService;
    private final PerfilUsuarioService perfilService;
    private final ContaService contaService;
    private final CategoriaService categoriaService;
    private final TransacaoService transacaoService;
    private final Scanner scanner = new Scanner(System.in);

    public MenuTerminal(CadastroUsuarioService cadastroService,
            LoginService loginService,
            PerfilUsuarioService perfilService,
            ContaService contaService,
            CategoriaService categoriaService,
            TransacaoService transacaoService) {
        this.cadastroService = cadastroService;
        this.loginService = loginService;
        this.perfilService = perfilService;
        this.contaService = contaService;
        this.categoriaService = categoriaService;
        this.transacaoService = transacaoService;
    }

    public void iniciar() {
        while (true) {
            System.out.println("\n=== APEX Financeiro ===");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Login");
            System.out.println("0 - Sair");
            int opcao = lerInteiro("Escolha: ");

            switch (opcao) {
                case 1 -> cadastrar();
                case 2 -> login();
                case 0 -> {
                    System.out.println("Até mais!");
                    return;
                }
                default -> System.out.println("Opção inválida");
            }
        }
    }

    private void cadastrar() {
        try {
            String nome = lerTexto("Nome: ");
            int idade = lerInteiro("Idade: ");
            String email = lerTexto("Email: ");
            String cpf = lerTexto("CPF: ");
            String telefone = lerTexto("Telefone: ");
            String cpfResponsavel = null;
            if (idade < 18) {
                cpfResponsavel = lerTexto("CPF do responsável: ");
            }
            String senha = lerTexto("Senha (mínimo 8 caracteres): ");
            String confirmacao = lerTexto("Confirme a senha: ");

            Usuario usuario = cadastroService.cadastrar(nome, idade, email, cpf,
                    telefone, cpfResponsavel, senha, confirmacao);
            System.out.println("Cadastro feito! Bem-vindo, " + usuario.getNome());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void login() {
        String email = lerTexto("Email: ");
        String senha = lerTexto("Senha: ");
        try {
            Usuario usuario = loginService.login(email, senha);
            System.out.println("Bem-vindo, " + usuario.getNome() + "!");
            menuPrincipal(usuario);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void menuPrincipal(Usuario usuario) {
        while (true) {
            System.out.println("\n=== Menu - " + usuario.getNome() + " ===");
            System.out.println("1 - Criar conta");
            System.out.println("2 - Listar contas");
            System.out.println("3 - Criar categoria");
            System.out.println("4 - Listar categorias");
            System.out.println("5 - Registrar entrada");
            System.out.println("6 - Registrar saída");
            System.out.println("7 - Transferir entre contas");
            System.out.println("8 - Pesquisar transações do mês");
            System.out.println("9 - Ver saldo");
            System.out.println("10 - Relatório do mês");
            System.out.println("11 - Editar meus dados");
            System.out.println("12 - Trocar senha");
            System.out.println("0 - Sair da conta");
            int opcao = lerInteiro("Escolha: ");

            try {
                switch (opcao) {
                    case 1 -> criarConta(usuario);
                    case 2 -> listarContas(usuario);
                    case 3 -> criarCategoria(usuario);
                    case 4 -> listarCategorias(usuario);
                    case 5 -> registrarEntrada(usuario);
                    case 6 -> registrarSaida(usuario);
                    case 7 -> transferir(usuario);
                    case 8 -> pesquisarMes(usuario);
                    case 9 -> verSaldo(usuario);
                    case 10 -> relatorioMes(usuario);
                    case 11 -> usuario = editarDados(usuario);
                    case 12 -> trocarSenha(usuario);
                    case 0 -> {
                        System.out.println("Você saiu da conta.");
                        return;
                    }
                    default -> System.out.println("Opção inválida");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private void criarConta(Usuario usuario) {
        String nome = lerTexto("Nome da conta (ex: Nubank): ");
        BigDecimal saldoInicial = lerValor("Saldo inicial: R$ ");
        Conta conta = contaService.criarConta(nome, saldoInicial, usuario.getEmail());
        System.out.println("Conta criada: " + conta.getId() + " - " + conta.getNome());
    }

    private void listarContas(Usuario usuario) {
        List<Conta> contas = contaService.listarContas(usuario.getEmail());
        if (contas.isEmpty()) {
            System.out.println("Nenhuma conta criada ainda.");
            return;
        }
        for (Conta conta : contas) {
            BigDecimal saldo = transacaoService.calcularSaldo(usuario.getEmail(), conta.getId());
            System.out.println(conta.getId() + " - " + conta.getNome() + " | Saldo: R$ " + saldo);
        }
    }

    private void criarCategoria(Usuario usuario) {
        String nome = lerTexto("Nome da categoria: ");
        System.out.println("1 - Receita");
        System.out.println("2 - Despesa");
        int opcao = lerInteiro("Tipo: ");
        TipoCategoria tipo = (opcao == 1) ? TipoCategoria.RECEITA : TipoCategoria.DESPESA;

        Categoria categoria = categoriaService.criarCategoria(nome, tipo, usuario.getEmail());
        System.out.println("Categoria criada: " + categoria.getId() + " - "
                + categoria.getNome() + " (" + categoria.getTipo() + ")");
    }

    private void listarCategorias(Usuario usuario) {
        List<Categoria> categorias = categoriaService.listarCategorias(usuario.getEmail());
        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria criada ainda.");
            return;
        }
        for (Categoria categoria : categorias) {
            System.out.println(categoria.getId() + " - " + categoria.getNome()
                    + " (" + categoria.getTipo() + ")");
        }
    }

    private void registrarEntrada(Usuario usuario) {
        Conta conta = escolherConta(usuario);
        if (conta == null)
            return;
        Categoria categoria = escolherCategoria(usuario, TipoCategoria.RECEITA);
        if (categoria == null)
            return;

        String descricao = lerTexto("Descrição: ");
        BigDecimal valor = lerValor("Valor: R$ ");
        FormaPagamento forma = escolherForma(true);
        LocalDate data = lerData();

        Transacao transacao = transacaoService.registrarEntrada(usuario.getEmail(),
                descricao, valor, forma, data, conta.getId(), categoria.getId());
        System.out.println("Entrada registrada: R$ " + transacao.getValor()
                + " - " + transacao.getDescricao());
    }

    private void registrarSaida(Usuario usuario) {
        Conta conta = escolherConta(usuario);
        if (conta == null)
            return;
        Categoria categoria = escolherCategoria(usuario, TipoCategoria.DESPESA);
        if (categoria == null)
            return;

        String descricao = lerTexto("Descrição: ");
        BigDecimal valor = lerValor("Valor: R$ ");
        FormaPagamento forma = escolherForma(false);
        int parcelas = 1;
        if (forma == FormaPagamento.CREDITO) {
            parcelas = lerInteiro("Parcelas (1 a 12): ");
        }
        LocalDate data = lerData();

        List<Transacao> registradas = transacaoService.registrarSaida(usuario.getEmail(),
                descricao, valor, forma, parcelas, data, conta.getId(), categoria.getId());
        if (registradas.size() == 1) {
            System.out.println("Saída registrada: R$ " + registradas.get(0).getValor()
                    + " - " + registradas.get(0).getDescricao());
        } else {
            System.out.println("Compra parcelada registrada em " + registradas.size()
                    + "x de R$ " + registradas.get(0).getValor());
        }
    }

    private void transferir(Usuario usuario) {
        System.out.println("Conta de origem:");
        Conta origem = escolherConta(usuario);
        if (origem == null)
            return;
        System.out.println("Conta de destino:");
        Conta destino = escolherConta(usuario);
        if (destino == null)
            return;

        BigDecimal valor = lerValor("Valor: R$ ");
        LocalDate data = lerData();

        transacaoService.transferir(usuario.getEmail(),
                "Transferência para " + destino.getNome(), valor, data,
                origem.getId(), destino.getId());
        System.out.println("Transferência feita: R$ " + valor
                + " de " + origem.getNome() + " para " + destino.getNome());
    }

    private void pesquisarMes(Usuario usuario) {
        Conta conta = escolherConta(usuario);
        if (conta == null)
            return;
        YearMonth mes = lerMes();

        List<Transacao> transacoes = transacaoService.pesquisarPorMes(
                usuario.getEmail(), conta.getId(), mes);
        if (transacoes.isEmpty()) {
            System.out.println("Nenhuma transação nesse mês.");
            return;
        }
        for (Transacao transacao : transacoes) {
            imprimir(transacao);
        }
    }

    private void verSaldo(Usuario usuario) {
        Conta conta = escolherConta(usuario);
        if (conta == null)
            return;

        System.out.println("Saldo atual: R$ "
                + transacaoService.calcularSaldo(usuario.getEmail(), conta.getId()));
        System.out.println("Despesas futuras: R$ "
                + transacaoService.calcularDespesasFuturas(usuario.getEmail(), conta.getId()));
        System.out.println("Saldo projetado: R$ "
                + transacaoService.calcularSaldoProjetado(usuario.getEmail(), conta.getId()));
    }

    private void relatorioMes(Usuario usuario) {
        Conta conta = escolherConta(usuario);
        if (conta == null)
            return;
        YearMonth mes = lerMes();

        RelatorioMensal relatorio = transacaoService.gerarRelatorioMensal(
                usuario.getEmail(), conta.getId(), mes);
        System.out.println("Receitas: R$ " + relatorio.getTotalReceitas());
        System.out.println("Despesas: R$ " + relatorio.getTotalDespesas());
        System.out.println("Resultado: R$ " + relatorio.getResultado());
        System.out.println("Gastos por categoria:");
        relatorio.getGastosPorCategoria().forEach((nome, total) -> System.out.println("  " + nome + ": R$ " + total));
    }

    private Usuario editarDados(Usuario usuario) {
        String novoNome = lerTexto("Novo nome: ");
        String novoEmail = lerTexto("Novo email: ");
        String novoTelefone = lerTexto("Novo telefone: ");

        Usuario atualizado = perfilService.editarDados(
                usuario.getEmail(), novoNome, novoEmail, novoTelefone);
        System.out.println("Dados atualizados!");
        return atualizado;
    }

    private void trocarSenha(Usuario usuario) {
        String senhaAtual = lerTexto("Senha atual: ");
        String novaSenha = lerTexto("Nova senha (mínimo 8 caracteres): ");
        String confirmacao = lerTexto("Confirme a nova senha: ");

        perfilService.trocarSenha(usuario.getEmail(), senhaAtual, novaSenha, confirmacao);
        System.out.println("Senha trocada com sucesso!");
    }

    private Conta escolherConta(Usuario usuario) {
        List<Conta> contas = contaService.listarContas(usuario.getEmail());
        if (contas.isEmpty()) {
            System.out.println("Crie uma conta primeiro (opção 1).");
            return null;
        }
        for (Conta conta : contas) {
            System.out.println(conta.getId() + " - " + conta.getNome());
        }
        long id = lerInteiro("ID da conta: ");
        return contas.stream()
                .filter(conta -> conta.getId() == id)
                .findFirst()
                .orElseGet(() -> {
                    System.out.println("Conta não encontrada.");
                    return null;
                });
    }

    private Categoria escolherCategoria(Usuario usuario, TipoCategoria tipo) {
        List<Categoria> categorias = categoriaService.listarPorTipo(usuario.getEmail(), tipo);
        if (categorias.isEmpty()) {
            System.out.println("Crie uma categoria de " + tipo + " primeiro (opção 3).");
            return null;
        }
        for (Categoria categoria : categorias) {
            System.out.println(categoria.getId() + " - " + categoria.getNome());
        }
        long id = lerInteiro("ID da categoria: ");
        return categorias.stream()
                .filter(categoria -> categoria.getId() == id)
                .findFirst()
                .orElseGet(() -> {
                    System.out.println("Categoria não encontrada.");
                    return null;
                });
    }

    private FormaPagamento escolherForma(boolean entrada) {
        while (true) {
            System.out.println("1 - Pix");
            System.out.println("2 - Débito");
            if (!entrada) {
                System.out.println("3 - Crédito");
            }
            int opcao = lerInteiro("Forma de pagamento: ");
            if (opcao == 1)
                return FormaPagamento.PIX;
            if (opcao == 2)
                return FormaPagamento.DEBITO;
            if (opcao == 3 && !entrada)
                return FormaPagamento.CREDITO;
            System.out.println("Opção inválida");
        }
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private BigDecimal lerValor(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem).replace(",", ".");
            try {
                return new BigDecimal(texto);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Exemplo: 150,00");
            }
        }
    }

    private LocalDate lerData() {
        while (true) {
            String texto = lerTexto("Data (dd/MM/yyyy, vazio = hoje): ");
            if (texto.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(texto, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Exemplo: 28/12/2026");
            }
        }
    }

    private YearMonth lerMes() {
        while (true) {
            String texto = lerTexto("Mês (MM/yyyy, vazio = mês atual): ");
            if (texto.isEmpty()) {
                return YearMonth.now();
            }
            try {
                return YearMonth.parse(texto, FORMATO_MES);
            } catch (DateTimeParseException e) {
                System.out.println("Mês inválido. Exemplo: 12/2026");
            }
        }
    }

    private void imprimir(Transacao transacao) {
        System.out.printf("%d | %s | %s | %s | R$ %s | %s%n",
                transacao.getId(), transacao.getData(), transacao.getTipo(),
                transacao.getFormaPagamento(), transacao.getValor(),
                transacao.getDescricao());
    }
}