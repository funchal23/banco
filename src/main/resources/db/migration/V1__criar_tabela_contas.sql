CREATE SEQUENCE seq_numero_conta START WITH 1 INCREMENT BY 1;

CREATE TABLE contas (
    id                UUID         PRIMARY KEY,
    numero_conta      BIGINT       NOT NULL UNIQUE,
    digito_verificador INTEGER     NOT NULL,
    tipo_documento    VARCHAR(4)   NOT NULL,
    numero_documento  VARCHAR(14)  NOT NULL UNIQUE,
    saldo             NUMERIC(19,2) NOT NULL DEFAULT 0,
    status            VARCHAR(20)  NOT NULL DEFAULT 'ATIVA',
    criado_em         TIMESTAMPTZ  NOT NULL
);
