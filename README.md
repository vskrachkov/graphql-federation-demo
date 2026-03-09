# GraphQL Federation Demo

Minimal Apollo Federation demo with Kotlin subgraphs built using Ktor + graphql-kotlin and composed by Apollo Router.

## Architecture

- `user-service` owns the federated `User` entity
- `post-service` owns `Post` and returns a federated `User` reference from `Post.author`
- Apollo Router composes both subgraphs into one GraphQL API

## Modules

- `user-service/`
- `post-service/`
- `router/`
- `scripts/`

## Local ports

- `user-service`: `8081`
- `post-service`: `8082`
- Apollo Router GraphQL endpoint: `4000`
- Router health check: `8088/health`

## Prerequisites

- Java 21+
- `curl`
- Apollo Rover
- Apollo Router

This repo already includes a checked-in Gradle wrapper and a local Router binary at `router/router`.
Rover is expected at `~/.rover/bin/rover`.

## Verify the code

```bash
./gradlew test
```

## Start everything

```bash
./scripts/start.sh
```

This starts both subgraphs in the background, composes the supergraph, and starts Apollo Router.
Logs and pid files are written under `.run/`.

## Run the subgraphs manually

In terminal 1:

```bash
./gradlew :user-service:run
```

In terminal 2:

```bash
./gradlew :post-service:run
```

## Compose the supergraph manually

```bash
APOLLO_ELV2_LICENSE=accept ~/.rover/bin/rover supergraph compose --config router/supergraph.yaml > router/supergraph.graphql
```

## Run Apollo Router manually

In terminal 3:

```bash
./router/router -s router/supergraph.graphql -c router/router.yaml
```

## Smoke test the federated API

```bash
./scripts/smoke-test.sh
```

This script starts the subgraphs and router, runs the federated query check, and then stops everything automatically.

## Stop background services

```bash
./scripts/stop.sh
```

## Example queries

### User-only query

```graphql
query {
  users {
    id
    name
    username
  }
}
```

Send to `http://localhost:8081/graphql`.

### Post-only query

```graphql
query {
  posts {
    id
    title
    body
    author {
      id
    }
  }
}
```

Send to `http://localhost:8082/graphql`.

### Federated query through Router

```graphql
query {
  posts {
    id
    title
    author {
      id
      name
      username
    }
  }
}
```

Send to `http://localhost:4000/`.

## What this demo proves

- Each Kotlin service is independently runnable
- `user-service` is the source of truth for `User`
- `post-service` only returns a `User(id)` federation reference
- Apollo Router fetches `User.name` and `User.username` from `user-service`
- Clients see a single GraphQL API even though data is split across services
