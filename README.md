# conta-corrente-api

API REST de conta corrente desenvolvida como desafio técnico. Permite abrir contas, realizar depósitos, saques e transferências, com controle de idempotência e proteção contra condições de corrida.

## Stack

- Java 21, Spring Boot 3.3.5
- PostgreSQL 16 + Flyway
- Arquitetura hexagonal (portas e adaptadores)

## Como rodar

Sobe o banco com Docker:

```bash
docker compose up -d
```

Depois sobe a aplicação:

```bash
./gradlew bootRun
```

A API fica disponível em `http://localhost:8080`.
Swagger UI em `http://localhost:8080/swagger-ui.html`.

## Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/api/v1/contas` | Abre uma nova conta |
| GET | `/api/v1/contas/{numeroConta}/extrato` | Consulta extrato paginado |
| POST | `/api/v1/contas/{numeroConta}/depositos` | Realiza depósito |
| POST | `/api/v1/contas/{numeroConta}/saques` | Realiza saque |
| POST | `/api/v1/transferencias` | Transferência entre contas |

Depósitos, saques e transferências exigem o header `Idempotency-Key` com um UUID único por operação.

O número de conta segue o formato `{numero}-{digito}` (ex: `1-1`). O dígito verificador é o último algarismo do número.

## Testando

Tem uma collection do Postman na raiz (`conta-corrente-api.postman_collection.json`). Abre lá, roda o "Abrir Conta" primeiro — ele já salva o número da conta como variável para as demais requisições.

Para rodar os testes unitários:

```bash
./gradlew test
```

## Notas

- Lock pessimista (`SELECT FOR UPDATE`) nas operações de débito para evitar race condition
- Transferências adquirem os locks sempre em ordem crescente de número de conta para evitar deadlock
- A idempotência serializa a resposta em JSON e armazena na tabela `chaves_idempotencia` — requisição repetida com a mesma chave retorna o cache sem reprocessar