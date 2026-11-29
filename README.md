# ecommerceAPI

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)
![Testcontainers](https://img.shields.io/badge/Testcontainers-31_testes-2496ED?logo=docker&logoColor=white)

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

## Tecnologias

- **Java 21** e **Spring Boot 4.1** (Web MVC, Data JPA, Validation, Actuator)
- **MySQL 8.4** com migrações versionadas pelo **Flyway**
- **Docker Compose** para subir o banco junto com a aplicação
- **Testcontainers** e **JUnit 5**: os 31 testes rodam contra um MySQL real em container, sem banco em memória
- **springdoc-openapi** para a documentação da API

## Próximos passos

- Processamento de pagamento orientado a eventos, com o pedido reagindo a eventos de pagamento aprovado ou recusado
- Paginação nas listagens
- Autenticação

## Autor

Desenvolvido por **Cauã Diniz** · [GitHub](https://github.com/cauaadev)
