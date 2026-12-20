# BankFlow

API REST de um sistema bancário desenvolvido com Java e Spring Boot. Contempla gerenciamento de usuários, contas, agências, gerentes, cartões, chaves Pix, boletos, investimentos, faturas, empréstimos, parcelas e lançamentos, com autenticação JWT, controle de acesso, processamento assíncrono com RabbitMQ e idempotência em transações.

## Tecnologias

- Java 21 e Spring Boot 4.2.0
- Spring Web MVC, Spring Data JPA, Spring Security e Bean Validation
- JWT (Auth0 / JJWT) e BCrypt
- PostgreSQL 17 e Flyway
- RabbitMQ (Spring AMQP)
- Maven
- Docker e Docker Compose
- Bucket4j
- Micrometer e Prometheus
- Springdoc OpenAPI
- Hibernate Envers e ShedLock

## Requisitos

- JDK 21
- Maven (ou Maven Wrapper)
- PostgreSQL 17
- RabbitMQ 3.x (ou superior)
- Docker e Docker Compose (para execução em containers)

## Configuração e execução

Crie o banco de dados `bankflow` no PostgreSQL, tenha uma instância do RabbitMQ disponível e configure as variáveis de ambiente:

```bash
export DB_USER=postgres
export DB_PASSWORD=sua_senha
export JWT_SECRET=uma_chave_secreta
export RABBITMQ_HOST=localhost
export RABBITMQ_PORT=5672
export RABBITMQ_USER=guest
export RABBITMQ_PASSWORD=guest
```

Inicie a aplicação:

```bash
./mvnw spring-boot:run
```

A API fica disponível em `http://localhost:8080`.

Para executar os testes:

```bash
./mvnw test
```

## Execução com Docker

O `Dockerfile` e o `compose.yaml` executam a API, o PostgreSQL e o RabbitMQ juntos. Crie um arquivo `.env` na raiz:

```env
DB_USER=postgres
DB_PASSWORD=sua_senha
JWT_SECRET=uma_chave_secreta
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
```

Execute:

```bash
docker compose up --build
```

Serviços disponíveis:

| Serviço | Endereço |
|---|---|
| API | `http://localhost:8080` |
| RabbitMQ (AMQP) | `localhost:5672` |
| RabbitMQ Management | `http://localhost:15672` |

Para parar os containers:

```bash
docker compose down      # mantém os dados
docker compose down -v   # remove também os dados do banco
```

## Autenticação

O sistema utiliza Spring Security e JWT. As senhas são armazenadas com BCrypt. Envie o token nas rotas protegidas:

```http
Authorization: Bearer <accessToken>
```

Endpoints de autenticação:

- `POST /usuarios/auth/registrar` — registro de usuário
- `POST /usuarios/auth/logar` — autenticação
- `POST /usuarios/auth/refresh` — renovação de token

O projeto possui regras de autorização para operações administrativas, gerentes e usuários autenticados. Tokens e credenciais devem ser mantidos em segurança e nunca publicados no repositório.

## Principais rotas

| Recurso | Rotas |
|---|---|
| Usuários | `/usuarios`, `/usuarios/me`, `/usuarios/agencia`, `/usuarios/auth/registrar`, `/usuarios/auth/logar`, `/usuarios/auth/refresh` |
| Agências | `/agencias` |
| Gerentes | `/gerentes`, `/gerentes/me`, `/gerentes/{id}`, `/gerentes/{id}/status` |
| Contas | `/contas`, `/contas/minha`, `/contas/agencia`, `/contas/{id}`, `/contas/agencia/{id}` |
| Endereços | `/enderecos`, `/enderecos/me`, `/enderecos/me/{id}`, `/enderecos/{id}` |
| Chaves Pix | `/chavepix`, `/chavepix/minhas`, `/chavepix/minhas/{id}`, `/chavepix/minhas/{id}/desativar`, `/chavepix/gerente` |
| Cartões | `/cartaos`, `/cartaos/me`, `/cartaos/gerente`, `/cartaos/{id}`, `/cartaos/gerente/{id}` |
| Transações | `/transacoes`, `/transacoes/minhas`, `/transacoes/gerente` |
| Boletos | `/boletos`, `/boletos/me`, `/boletos/{id}/me`, `/boletos/gerente` |
| Investimentos | `/investimentos`, `/investimentos/meus`, `/investimentos/meus/{id}`, `/investimentos/gerente` |
| Faturas | `/faturas`, `/faturas/minhas`, `/faturas/gerente`, `/faturas/{id}` |
| Empréstimos | `/emprestimos`, `/emprestimos/meus`, `/emprestimos/meus/{id}`, `/emprestimos/gerente`, `/emprestimos/gerente/{id}` |
| Parcelas | `/parcelas`, `/parcelas/minhas`, `/parcelas/gerente`, `/parcelas/{id}` |
| Lançamentos | `/lancamentos`, `/lancamentos/meus`, `/lancamentos/gerente` |

As listagens utilizam paginação do Spring Data, com parâmetros como `page`, `size` e `sort`. As regras de acesso estão centralizadas na configuração do Spring Security.

## Idempotência em transações

As operações de transação são idempotentes: cada requisição carrega uma chave única (`idempotenciaKey`) que identifica a operação. Se o mesmo cliente repetir a requisição com a mesma chave (por timeout, retry automático ou clique duplo), a transação **não é executada novamente** e o resultado da primeira execução é retornado.

Isso evita efeitos duplicados, como débitos ou transferências repetidas.

```json
{
  "idempotenciaKey": "7f9c2b1e-3a4d-4c8e-9b21-5d6e8f0a1b2c",
  ...
}
```

Boas práticas para o cliente:

- Gere uma chave única por operação (UUID v4 é recomendado).
- Reutilize a mesma chave apenas ao repetir **a mesma** operação.
- Use uma chave nova para cada nova transação.

A chave `idempotenciaKey` possui restrição de unicidade no banco de dados, o que garante a proteção mesmo em cenários de concorrência.

## Mensageria com RabbitMQ

O RabbitMQ é utilizado para o processamento assíncrono de eventos gerados pelas transações, desacoplando a API das tarefas posteriores (notificações, integrações e webhooks).

### Outbox Pattern

Para garantir que nenhum evento seja perdido (ou publicado sem que a transação tenha sido confirmada), o projeto usa o **Transactional Outbox Pattern**:

1. A transação de negócio e o registro do evento (`OutboxEvent`) são gravados **na mesma transação de banco de dados**.
2. Uma tarefa agendada lê os eventos pendentes da tabela de outbox e os publica no RabbitMQ.
3. Após a publicação, o evento é marcado como processado.
4. O ShedLock garante que apenas uma instância da aplicação execute a publicação por vez, mesmo com múltiplas réplicas.

### Entidades de eventos

| Entidade | Responsabilidade |
|---|---|
| `OutboxEvent` | Evento pendente de publicação no RabbitMQ. Possui `idempotenciaKey` para evitar eventos duplicados. |
| `WebhookEvent` | Registro dos eventos de webhook (envio/recebimento). Possui `idempotenciaKey` para que o mesmo evento não seja processado mais de uma vez. |

Ambas as entidades usam `idempotenciaKey` com restrição de unicidade. Como o RabbitMQ oferece entrega *at-least-once*, os consumidores também verificam a chave antes de processar, tornando o consumo seguro contra mensagens duplicadas.

### Fluxo resumido

```text
Requisição (idempotenciaKey)
        │
        ▼
 Transação + OutboxEvent  ──(mesma transação no PostgreSQL)
        │
        ▼
 Publisher agendado (ShedLock)
        │
        ▼
     RabbitMQ
        │
        ▼
 Consumidor ──► WebhookEvent (deduplicado por idempotenciaKey)
```

## Observabilidade e documentação

O projeto inclui Actuator, Micrometer e Prometheus. Também utiliza Hibernate Envers para auditoria e ShedLock para coordenação de tarefas agendadas. O painel de gerenciamento do RabbitMQ permite acompanhar filas, mensagens e consumidores.

## Estrutura

```text
src/main/java/com/bankflow/joao/
├── config/       # Configurações, segurança, filtros e RabbitMQ
├── controller/   # Endpoints REST
├── domain/       # Entidades e regras de domínio
├── dto/          # DTOs de request e response
├── mapper/       # Conversão entre objetos
├── repository/   # Repositórios JPA
└── service/      # Regras de negócio, outbox e mensageria

src/main/resources/
└── application.properties
Dockerfile
compose.yaml
```

## Autor

**João Vitor de Jesus Alves** · [GitHub](https://github.com/JoaoVitorAlves-dev)
