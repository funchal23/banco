-- =============================================================
-- CONTAS
-- =============================================================

-- Todas as contas
SELECT
    numero_conta || '-' || digito_verificador AS numero_conta,
    tipo_documento,
    numero_documento,
    saldo,
    status,
    criado_em AT TIME ZONE 'America/Sao_Paulo' AS criado_em
FROM contas
ORDER BY numero_conta;

-- Saldo de uma conta específica
-- SELECT numero_conta || '-' || digito_verificador AS numero_conta, saldo
-- FROM contas WHERE numero_conta = 1;

-- =============================================================
-- MOVIMENTAÇÕES
-- =============================================================

-- Todas as movimentações com número de conta legível
SELECT
    m.tipo,
    m.valor,
    m.saldo_apos,
    c.numero_conta || '-' || c.digito_verificador AS conta,
    m.transacao_id,
    m.criado_em AT TIME ZONE 'America/Sao_Paulo' AS criado_em
FROM movimentacoes m
JOIN contas c ON c.id = m.conta_id
ORDER BY m.criado_em DESC;

-- Extrato de uma conta específica
-- SELECT
--     m.tipo,
--     m.valor,
--     m.saldo_apos,
--     m.criado_em AT TIME ZONE 'America/Sao_Paulo' AS criado_em
-- FROM movimentacoes m
-- JOIN contas c ON c.id = m.conta_id
-- WHERE c.numero_conta = 1
-- ORDER BY m.criado_em DESC;

-- Transferências: débito e crédito agrupados pelo mesmo transacao_id
SELECT
    m.transacao_id,
    m.tipo,
    m.valor,
    c.numero_conta || '-' || c.digito_verificador AS conta,
    cr.numero_conta || '-' || cr.digito_verificador AS conta_relacionada,
    m.criado_em AT TIME ZONE 'America/Sao_Paulo' AS criado_em
FROM movimentacoes m
JOIN contas c  ON c.id  = m.conta_id
LEFT JOIN contas cr ON cr.id = m.conta_relacionada_id
WHERE m.tipo IN ('TRANSFERENCIA_DEBITO', 'TRANSFERENCIA_CREDITO')
ORDER BY m.transacao_id, m.tipo;

-- =============================================================
-- IDEMPOTÊNCIA
-- =============================================================

-- Todas as chaves registradas
SELECT
    chave,
    LENGTH(resposta) AS tamanho_resposta,
    criado_em AT TIME ZONE 'America/Sao_Paulo' AS criado_em
FROM chaves_idempotencia
ORDER BY criado_em DESC;

-- =============================================================
-- VISÃO GERAL (resumo)
-- =============================================================

SELECT
    (SELECT COUNT(*) FROM contas)              AS total_contas,
    (SELECT COUNT(*) FROM movimentacoes)       AS total_movimentacoes,
    (SELECT COUNT(*) FROM chaves_idempotencia) AS total_chaves_idempotencia,
    (SELECT COALESCE(SUM(saldo), 0) FROM contas WHERE status = 'ATIVA') AS saldo_total_sistema;

-- =============================================================
-- FLYWAY (histórico de migrações)
-- =============================================================

SELECT version, description, installed_on, success
FROM flyway_schema_history
ORDER BY installed_rank;
