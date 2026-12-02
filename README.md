# academia

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/academia-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- REST ([guide](https://quarkus.io/guides/rest)): Build RESTful web services and APIs using Jakarta REST (formerly JAX-RS)
- SmallRye OpenAPI ([guide](https://quarkus.io/guides/openapi-swaggerui)): Generate OpenAPI schemas and serve Swagger UI for REST API documentation
- REST Jackson ([guide](https://quarkus.io/guides/rest#json-serialisation)): Jackson serialization support for Quarkus REST. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it
- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplified JPA/Hibernate data access layer with active record and repository patterns
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Ecommerce de planos de acesso

Os usuários autenticados podem consultar planos ativos, criar pedidos e consultar
os próprios pedidos/acessos. `ADM` e `ATENDENTE` gerenciam o catálogo, consultam
todos os pedidos/acessos e decidem pagamentos.

O fluxo principal é:

1. consultar `GET /planos-acesso`;
2. criar `POST /pedidos` com `planoId`, quantidade e forma de pagamento;
3. aprovar `POST /pedidos/{id}/pagamentos/aprovar` ou recusar
   `POST /pedidos/{id}/pagamentos/recusar`;
4. consultar o benefício em `GET /acessos/me`.

Exemplo de checkout:

```json
{
  "itens": [
    {
      "planoId": 1,
      "quantidade": 2
    }
  ],
  "formaPagamento": "PIX"
}
```

Preço, duração, total, comprador, datas e status são controlados pelo servidor. A
duração vendida é registrada no item e a quantidade multiplica esse período. Se o
usuário já tiver acesso ao mesmo plano, o novo período começa ao fim do período
anterior. Aprovação do pagamento e criação do acesso ocorrem na mesma transação.

Um pedido aberto pode ser cancelado em `POST /pedidos/{id}/cancelar`. Depois do
pagamento, cancelamento ou estorno não são permitidos. Pagamentos recusados não
concedem acesso; crie outro pedido para uma nova tentativa.

| Endpoint | Acesso |
| --- | --- |
| `GET /planos-acesso` e `GET /planos-acesso/{id}` | Usuário autenticado |
| `POST`, `PUT` e `PATCH` em `/planos-acesso` | ADM, ATENDENTE |
| `POST /pedidos` | Usuário autenticado |
| `GET /pedidos/me` e `GET /pedidos/{id}` | Comprador; ADM/ATENDENTE também podem consultar |
| `GET /pedidos` | ADM, ATENDENTE |
| `POST /pedidos/{id}/cancelar` | Comprador; ADM/ATENDENTE também podem cancelar |
| `POST /pedidos/{id}/pagamentos/*` | ADM, ATENDENTE |
| `GET /acessos/me` | Usuário autenticado |
| `GET /acessos` | ADM, ATENDENTE |

### Pessoa, paciente e psicólogo

`Paciente` e `Psicologo` possuem cada um um relacionamento um-para-um com `Pessoa`.
Para associar um segundo papel à mesma pessoa, envie o `pessoaId` retornado ao criar
o primeiro papel e repita seus dados básicos. A associação preserva os dados da pessoa
existente. Sem `pessoaId`, a API cria uma nova pessoa.

Por exemplo, crie um paciente e use seu `pessoaId` na requisição para criar o
psicólogo:

```json
{
  "nome": "Ana Clara Souza",
  "cpf": "12345678901",
  "email": "ana.clara@email.com",
  "crp": "CRP-23/1001",
  "pessoaId": 1
}
```

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)


[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)


### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)
