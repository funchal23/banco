CREATE TABLE movimentacoes (
    id                   UUID          PRIMARY KEY,
    transacao_id         UUID          NOT NULL,
    conta_id             UUID          NOT NULL REFERENCES contas(id),
    tipo                 VARCHAR(30)   NOT NULL,
    valor                NUMERIC(19,2) NOT NULL,
    saldo_apos           NUMERIC(19,2) NOT NULL,
    numero_conta_relacionada VARCHAR(20),
    criado_em            TIMESTAMPTZ   NOT NULL
);

CREATE INDEX idx_movimentacoes_conta_criado_em ON movimentacoes(conta_id, criado_em);
