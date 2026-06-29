CREATE TABLE chaves_idempotencia (
    chave     VARCHAR(255) PRIMARY KEY,
    resposta  TEXT         NOT NULL,
    criado_em TIMESTAMPTZ  NOT NULL
);
