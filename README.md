# E-commerce API

API REST de e-commerce para cadastro de usuários e itens, criação de pedidos com controle de estoque e acompanhamento do status de pagamento via Pix ou cartão.

## Modelagem

```mermaid
erDiagram
    USERS ||--o{ ORDERS : realiza
    ORDERS ||--|{ ORDER_ITEMS : contem
    ITEMS ||--o{ ORDER_ITEMS : compoe

    USERS {
        varchar(16) id PK
        varchar name
        varchar email UK
    }
    ITEMS {
        varchar(8) id PK
        varchar name
        int stock
        decimal price
    }
    ORDERS {
        varchar(67) id PK
        varchar(16) user_id FK
        varchar status
        varchar payment_method
        decimal total
    }
    ORDER_ITEMS {
        bigint id PK
        varchar(67) order_id FK
        varchar(8) item_id FK
        int quantity
        decimal unit_price
    }
```

| Entidade | Formato do id | Exemplo |
|---|---|---|
| Item | 8 caracteres alfanuméricos | `elLN2LlP` |
| User | 16 caracteres alfanuméricos | `WSLAxeKWnLBPq1Vz` |
| Order | 64 caracteres em 4 blocos de 16 | `rdfzGJjpaoEuVkZa-GDNVTKFGNCs4wyab-6praRSbyru16mFwz-RqZsn6m69eEJRcMb` |

Os ids são gerados com `SecureRandom` por um gerador próprio do Hibernate (`@RandomId`) e armazenados com collation binária, já que `aB3x` e `AB3X` são ids diferentes.

## Regras de negócio

**Estoque nunca fica negativo, nem com pedidos simultâneos.** A baixa é feita em um único `UPDATE ... WHERE stock >= quantidade` no banco, em vez de ler o estoque, subtrair na aplicação e salvar. Dois clientes comprando a última unidade ao mesmo tempo resultam em um pedido aprovado e outro recusado.

**Pedido é tudo ou nada.** Se um dos itens não tiver estoque, a transação é desfeita e as quantidades já reservadas dos outros itens voltam ao estoque.

**O valor do pedido é calculado no servidor.** O cliente envia apenas os itens e as quantidades; o preço unitário é copiado do item no momento da compra, preservando o valor original no histórico mesmo que o preço mude depois.

**Status só avança a partir de pendente.**

```mermaid
stateDiagram-v2
    [*] --> PENDING: pedido criado
    PENDING --> PAID: pagar
    PENDING --> CANCELED: cancelar
    PAID --> [*]
    CANCELED --> [*]
```

Pagar ou cancelar um pedido que não está pendente retorna `422`. O pedido é bloqueado com `SELECT ... FOR UPDATE` durante a transição, o que impede que um pagamento e um cancelamento simultâneos sejam aceitos juntos. O cancelamento devolve as quantidades ao estoque.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/users` | Cadastra usuário |
| `GET` | `/users` | Lista usuários |
| `GET` | `/users/{id}` | Busca usuário |
| `GET` | `/users/{id}/orders` | Lista os pedidos do usuário |
| `POST` | `/items` | Cadastra item |
| `PUT` | `/items/{id}` | Atualiza nome, estoque e valor |
| `GET` | `/items` | Lista itens |
| `GET` | `/items/{id}` | Busca item |
| `POST` | `/orders` | Cria pedido |
| `GET` | `/orders/{id}` | Busca pedido com itens |
| `POST` | `/orders/{id}/pay` | Marca o pedido como pago |
| `POST` | `/orders/{id}/cancel` | Cancela o pedido e devolve o estoque |

Erros seguem o padrão ProblemDetail (RFC 9457): `400` para dados inválidos, `404` para recurso inexistente, `409` para e-mail já cadastrado e `422` para regra de negócio violada. A documentação interativa fica em `/swagger-ui.html`.

## Testes

Os 31 testes de integração usam JUnit 5 e Testcontainers e rodam contra um MySQL real em container, sem banco em memória.

## Stack

<img src="https://img.shields.io/badge/JAVA_21-161b22?style=for-the-badge&logo=openjdk&logoColor=f89820" alt="Java 21"/> <img src="https://img.shields.io/badge/SPRING_BOOT-161b22?style=for-the-badge&logo=springboot&logoColor=6DB33F" alt="Spring Boot"/> <img src="https://img.shields.io/badge/MYSQL-161b22?style=for-the-badge&logo=mysql&logoColor=4479A1" alt="MySQL"/> <img src="https://img.shields.io/badge/FLYWAY-161b22?style=for-the-badge&logo=flyway&logoColor=CC0200" alt="Flyway"/> <img src="https://img.shields.io/badge/DOCKER-161b22?style=for-the-badge&logo=docker&logoColor=2496ED" alt="Docker"/> <img src="https://img.shields.io/badge/JUNIT_5-161b22?style=for-the-badge&logo=junit5&logoColor=25A162" alt="JUnit 5"/> <img src="https://img.shields.io/badge/TESTCONTAINERS-161b22?style=for-the-badge&logo=docker&logoColor=2496ED" alt="Testcontainers"/> <img src="https://img.shields.io/badge/SWAGGER-161b22?style=for-the-badge&logo=swagger&logoColor=85EA2D" alt="Swagger"/>
