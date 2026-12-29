# APEX — Controle Financeiro em Java

Sistema de controle financeiro pessoal desenvolvido em **Java puro**, com menu interativo no terminal. O projeto foi construído para praticar lógica de programação, Programação Orientada a Objetos e organização de código em camadas, sem depender de frameworks nesta primeira etapa.

> **Status:** versão funcional em memória. Os dados são mantidos durante a execução e ainda não são persistidos após o programa ser encerrado.

## Funcionalidades

### Usuários
- Cadastro com validação de nome, idade, email, CPF, telefone e senha
- Regra de idade mínima de 15 anos
- Usuários de 15 a 17 anos precisam informar o CPF do responsável
- Login com verificação de senha
- Senha armazenada somente como hash, usando PBKDF2 com salt
- Edição de nome, email e telefone
- Troca de senha exigindo a senha atual

### Contas e categorias
- Criação e listagem de contas financeiras
- Saldo inicial por conta
- Criação e listagem de categorias de receita e despesa
- Bloqueio de contas e categorias duplicadas para o mesmo usuário
- Arquivamento de contas e categorias sem apagar o histórico

### Receitas e despesas
- Registro de entradas e saídas
- Formas de pagamento: Pix, débito e crédito
- Crédito parcelado em até 12 vezes
- Geração automática das parcelas nos meses seguintes
- Validação de conta, categoria, proprietário e tipo do lançamento
- Pesquisa de transações por mês

### Transferências
- Transferência entre contas do mesmo usuário
- Validação de contas diferentes
- Validação de saldo suficiente na conta de origem
- Transferência registrada uma única vez, ligando origem e destino
- Transferências não são contadas como receita nem despesa no relatório mensal

### Saldo e relatórios
- Saldo atual calculado a partir do saldo inicial e das transações vencidas
- Total de despesas futuras
- Saldo projetado considerando lançamentos futuros
- Relatório mensal com:
  - total de receitas;
  - total de despesas;
  - resultado do mês;
  - gastos agrupados por categoria, do maior para o menor.

## Regras de negócio

- O valor de uma transação é sempre positivo; o tipo define se ele soma ou subtrai do saldo.
- Valores monetários usam `BigDecimal`, evitando erros de arredondamento de `double`.
- Receita não pode ser registrada no crédito.
- Somente crédito pode ser parcelado.
- Conta ou categoria arquivada não recebe novos lançamentos.
- Um usuário não acessa contas, categorias ou transações de outro usuário.
- O saldo não é atualizado manualmente: ele é calculado a partir das transações.

## Tecnologias e conceitos aplicados

- Java 17 ou superior
- Programação Orientada a Objetos
- Encapsulamento e validações nos construtores e setters
- Interfaces e injeção de dependências pelo construtor
- Enums para tipos e formas de pagamento
- `BigDecimal` para valores monetários
- `LocalDate` e `YearMonth` para datas e pesquisa mensal
- `Optional` para buscas que podem não encontrar resultado
- Collections: `List`, `Map`, `ConcurrentHashMap` e streams
- PBKDF2 com salt para proteção das senhas
- Organização por funcionalidade, separando entidade, repository e service

## Estrutura do projeto

```text
APEX/
└── Conta_APEX/
    ├── Apex.java
    ├── MenuTerminal.java
    ├── Usuario/
    │   ├── Usuario.java
    │   ├── SenhaEncoder.java
    │   ├── Pbkdf2SenhaEncoder.java
    │   ├── UsuarioRepository.java
    │   ├── UsuarioRepositoryMemoria.java
    │   └── Service/
    │       ├── CadastroUsuarioService.java
    │       ├── LoginService.java
    │       └── PerfilUsuarioService.java
    ├── Conta/
    │   ├── Conta.java
    │   ├── ContaRepository.java
    │   ├── ContaRepositoryMemoria.java
    │   └── Service/
    │       └── ContaService.java
    ├── Categoria/
    │   ├── Categoria.java
    │   ├── TipoCategoria.java
    │   ├── CategoriaRepository.java
    │   ├── CategoriaRepositoryMemoria.java
    │   └── Service/
    │       └── CategoriaService.java
    └── Transacao/
        ├── Transacao.java
        ├── TipoTransacao.java
        ├── FormaPagamento.java
        ├── RelatorioMensal.java
        ├── TransacaoRepository.java
        ├── TransacaoRepositoryMemoria.java
        └── Service/
            └── TransacaoService.java
```

## Como executar

Pré-requisito: JDK 17 ou superior instalado.

Na raiz do repositório, entre na pasta `APEX`, compile os arquivos e execute a classe principal:

```bash
cd APEX
find Conta_APEX -name "*.java" > sources.txt
javac @sources.txt
java Conta_APEX.Apex
```

Ao iniciar, o sistema exibe o menu de cadastro e login. Depois do login, é possível criar contas e categorias, registrar movimentações, transferir entre contas, pesquisar um mês, consultar o saldo e gerar o relatório mensal.

## Limitações atuais

- Os dados ficam somente em memória e são perdidos ao encerrar o programa.
- Ainda não há banco de dados nem API REST.
- A senha é exibida enquanto é digitada no terminal.
- A validação de CPF confere o formato e rejeita números com todos os dígitos iguais, mas ainda não valida os dígitos verificadores.

## Próximos passos

- Persistir os dados, inicialmente em arquivo e depois em banco de dados
- Estudar SQL e PostgreSQL
- Evoluir o back-end para Spring Boot e API REST
- Adicionar testes automatizados
- Permitir alterar e excluir transações
- Melhorar a experiência do menu no terminal

## Autor

Desenvolvido por **Kayke Augusto**, estudante de Análise e Desenvolvimento de Sistemas, como projeto de estudo e prática de desenvolvimento back-end com Java.

- GitHub: [@kayke7899-cmd](https://github.com/kayke7899-cmd)
- LinkedIn: [Kayke Augusto](https://www.linkedin.com/in/kayke-augusto-473264413/)
