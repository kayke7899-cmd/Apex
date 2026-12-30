# APEX — Controle Financeiro em Java

Sistema de controle financeiro pessoal desenvolvido em **Java**, com menu interativo no terminal e persistência em **PostgreSQL** usando **JDBC**.

O projeto foi construído para praticar lógica de programação, Programação Orientada a Objetos, organização em camadas, SQL e integração entre Java e banco de dados, sem depender de frameworks nesta etapa.

> **Status:** versão funcional com persistência em PostgreSQL. Usuários, contas, categorias e transações continuam salvos depois que o programa é encerrado.

## Funcionalidades

### Usuários

- Cadastro com validação de nome, idade, email, CPF, telefone e senha
- Regra de idade mínima de 15 anos
- Usuários de 15 a 17 anos precisam informar o CPF do responsável
- Login com verificação de senha
- Senha armazenada somente como hash, usando PBKDF2 com salt
- Edição de nome, email e telefone
- Troca de senha exigindo a senha atual
- Bloqueio de email e CPF duplicados também no banco de dados

### Contas e categorias

- Criação e listagem de contas financeiras
- Saldo inicial por conta
- Criação e listagem de categorias de receita e despesa
- Bloqueio de contas duplicadas para o mesmo usuário
- Bloqueio de categorias duplicadas com o mesmo nome e tipo
- Estrutura de arquivamento sem apagar o histórico

### Receitas e despesas

- Registro de entradas e saídas
- Formas de pagamento: Pix, débito e crédito
- Crédito parcelado em até 12 vezes
- Geração automática das parcelas nos meses seguintes
- Validação de conta, categoria, proprietário e tipo do lançamento
- Pesquisa de transações por mês
- Salvamento das parcelas em transação no banco: ou todas são gravadas, ou nenhuma é gravada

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
- Valores monetários usam `BigDecimal` no Java e `NUMERIC(12, 2)` no PostgreSQL.
- Receita não pode ser registrada no crédito.
- Somente crédito pode ser parcelado.
- Conta ou categoria arquivada não recebe novos lançamentos.
- Um usuário não acessa contas, categorias ou transações de outro usuário.
- O saldo não é atualizado manualmente: ele é calculado a partir das transações.
- Transferência entre contas próprias não é receita nem despesa.

## Tecnologias e conceitos aplicados

- Java 17 ou superior
- Maven
- PostgreSQL
- JDBC com `PreparedStatement`
- Programação Orientada a Objetos
- Encapsulamento e validações nos construtores e setters
- Interfaces e injeção de dependências pelo construtor
- Repository Pattern
- Enums para tipos e formas de pagamento
- `BigDecimal` para valores monetários
- `LocalDate` e `YearMonth` para datas e pesquisa mensal
- `Optional` para buscas que podem não encontrar resultado
- Collections e streams
- PBKDF2 com salt para proteção das senhas
- Chaves primárias e estrangeiras
- `UNIQUE`, `CHECK`, `DEFAULT` e índices únicos parciais no PostgreSQL
- Transação de banco com `commit` e `rollback` no salvamento das parcelas

## Estrutura do projeto

```text
Apex/
├── README.md
├── .gitignore
└── APEX/
    ├── pom.xml
    ├── database/
    │   └── schema.sql
    └── Conta_APEX/
        ├── Apex.java
        ├── MenuTerminal.java
        ├── Banco/
        │   └── ConexaoBanco.java
        ├── Usuario/
        │   ├── Usuario.java
        │   ├── SenhaEncoder.java
        │   ├── Pbkdf2SenhaEncoder.java
        │   ├── UsuarioRepository.java
        │   ├── UsuarioRepositoryMemoria.java
        │   ├── UsuarioRepositoryJdbc.java
        │   └── Service/
        │       ├── CadastroUsuarioService.java
        │       ├── LoginService.java
        │       └── PerfilUsuarioService.java
        ├── Conta/
        │   ├── Conta.java
        │   ├── ContaRepository.java
        │   ├── ContaRepositoryMemoria.java
        │   ├── ContaRepositoryJdbc.java
        │   └── Service/
        │       └── ContaService.java
        ├── Categoria/
        │   ├── Categoria.java
        │   ├── TipoCategoria.java
        │   ├── CategoriaRepository.java
        │   ├── CategoriaRepositoryMemoria.java
        │   ├── CategoriaRepositoryJdbc.java
        │   └── Service/
        │       └── CategoriaService.java
        └── Transacao/
            ├── Transacao.java
            ├── TipoTransacao.java
            ├── FormaPagamento.java
            ├── RelatorioMensal.java
            ├── TransacaoRepository.java
            ├── TransacaoRepositoryMemoria.java
            ├── TransacaoRepositoryJdbc.java
            └── Service/
                └── TransacaoService.java
```

Os repositories em memória foram mantidos para estudo e testes sem banco. O programa principal usa os repositories JDBC.

## Como executar

### Pré-requisitos

- JDK 17 ou superior
- Maven
- PostgreSQL

### 1. Criar o banco de dados

Se o usuário e o banco ainda não existirem:

```bash
sudo -u postgres createuser --pwprompt kayke
sudo -u postgres createdb -O kayke apex
```

Depois, na raiz do repositório, crie as tabelas:

```bash
psql -h localhost -U kayke -d apex -f APEX/database/schema.sql
```

### 2. Definir a senha do banco

A senha não fica no código. Ela é lida da variável de ambiente `APEX_DB_PASSWORD`:

```bash
read -rsp "Senha do PostgreSQL: " APEX_DB_PASSWORD
echo
export APEX_DB_PASSWORD
```

Opcionalmente, também é possível definir:

```bash
export APEX_DB_URL="jdbc:postgresql://localhost:5432/apex"
export APEX_DB_USER="kayke"
```

### 3. Compilar e executar

Na raiz do repositório:

```bash
cd APEX
mvn compile
java -cp "target/classes:$HOME/.m2/repository/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar" Conta_APEX.Apex
```

Ao iniciar, o sistema exibe o menu de cadastro e login. Depois do login, é possível criar contas e categorias, registrar movimentações, transferir entre contas, pesquisar um mês, consultar o saldo e gerar o relatório mensal.

## Limitações atuais

- Ainda não há API REST.
- A senha é exibida enquanto é digitada no terminal.
- A validação de CPF confere o formato e rejeita números com todos os dígitos iguais, mas ainda não valida os dígitos verificadores.
- O arquivamento de contas e categorias ainda precisa de atualização persistente nos repositories e de opção no menu.
- Ainda não há testes automatizados.

## Próximos passos

- Adicionar testes automatizados
- Persistir edição e arquivamento de contas e categorias
- Permitir alterar e excluir transações
- Estudar HTTP e APIs REST
- Evoluir o back-end para Spring Boot
- Melhorar a experiência do menu no terminal

## Autor

Desenvolvido por **Kayke Augusto**, estudante de Análise e Desenvolvimento de Sistemas, como projeto de estudo e prática de desenvolvimento back-end com Java.

- GitHub: [@kayke7899-cmd](https://github.com/kayke7899-cmd)
- LinkedIn: [Kayke Augusto](https://www.linkedin.com/in/kayke-augusto-473264413/)