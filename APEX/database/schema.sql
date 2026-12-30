CREATE TABLE usuarios (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    cpf TEXT NOT NULL UNIQUE,
    cpf_responsavel TEXT,
    idade INTEGER NOT NULL CHECK (idade >= 15),
    telefone TEXT,
    senha_hash TEXT NOT NULL,

    CHECK (idade >= 18 OR cpf_responsavel IS NOT NULL),
    CHECK (cpf_responsavel IS NULL OR cpf_responsavel <> cpf)
);

CREATE TABLE contas (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios (id),
    nome TEXT NOT NULL,
    saldo_inicial NUMERIC(12, 2) NOT NULL DEFAULT 0
        CHECK (saldo_inicial >= 0),
    arquivada BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE categorias (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios (id),
    nome TEXT NOT NULL,
    tipo TEXT NOT NULL CHECK (tipo IN ('RECEITA', 'DESPESA')),
    arquivada BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE transacoes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    conta_id BIGINT NOT NULL REFERENCES contas (id),
    conta_destino_id BIGINT REFERENCES contas (id),
    categoria_id BIGINT REFERENCES categorias (id),
    descricao TEXT NOT NULL,
    valor NUMERIC(12, 2) NOT NULL CHECK (valor > 0),
    tipo TEXT NOT NULL
        CHECK (tipo IN ('RECEITA', 'DESPESA', 'TRANSFERENCIA')),
    forma_pagamento TEXT NOT NULL
        CHECK (forma_pagamento IN ('DEBITO', 'CREDITO', 'PIX')),
    parcelas INTEGER NOT NULL DEFAULT 1
        CHECK (parcelas BETWEEN 1 AND 12),
    data DATE NOT NULL,

    CHECK (
        conta_destino_id IS NULL
        OR conta_destino_id <> conta_id
    ),
    CHECK (
        (
            tipo = 'TRANSFERENCIA'
            AND conta_destino_id IS NOT NULL
            AND categoria_id IS NULL
        )
        OR
        (
            tipo <> 'TRANSFERENCIA'
            AND conta_destino_id IS NULL
            AND categoria_id IS NOT NULL
        )
    ),
    CHECK (
        (
            forma_pagamento = 'CREDITO'
            AND parcelas BETWEEN 1 AND 12
        )
        OR
        (
            forma_pagamento <> 'CREDITO'
            AND parcelas = 1
        )
    ),
    CHECK (
        tipo <> 'RECEITA'
        OR forma_pagamento <> 'CREDITO'
    )
);

CREATE UNIQUE INDEX contas_usuario_nome_ativo_unique
ON contas (usuario_id, LOWER(BTRIM(nome)))
WHERE arquivada = FALSE;

CREATE UNIQUE INDEX categorias_usuario_nome_tipo_ativa_unique
ON categorias (usuario_id, LOWER(BTRIM(nome)), tipo)
WHERE arquivada = FALSE;
