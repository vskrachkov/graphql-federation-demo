# AGENTS.md

Guidance for coding agents working in this repository.

## Project summary

This is a minimal Apollo Federation demo in a single Gradle monorepo.

- `user-service` owns the federated `User` entity
- `post-service` owns `Post` and returns `User(id)` references
- Apollo Router composes both subgraphs into one GraphQL API
- Data is in-memory only; keep the demo simple

## Repo layout

- `user-service/` — Ktor + graphql-kotlin subgraph for `User`
- `post-service/` — Ktor + graphql-kotlin subgraph for `Post`
- `router/` — Router config and composed supergraph schema
- `scripts/` — helper scripts
- `docs/` — planning and design docs

## Working rules

- Preserve the minimal-demo scope
- Prefer simple in-memory code over abstraction-heavy designs
- Do not add service-to-service HTTP calls between subgraphs
- Keep federation focused on `Post.author -> User`
- Prefer small, local changes over broad refactors
- Update `README.md` when local run or verification steps change

## Build and test

Run tests:

```bash
./gradlew test
```

Compile services individually:

```bash
./gradlew :user-service:compileKotlin :post-service:compileKotlin
```

Start everything:

```bash
./scripts/start.sh
```

Run services manually:

```bash
./gradlew :user-service:run
./gradlew :post-service:run
```

Compose supergraph:

```bash
APOLLO_ELV2_LICENSE=accept ~/.rover/bin/rover supergraph compose --config router/supergraph.yaml > router/supergraph.graphql
```

Run router manually:

```bash
./router/router -s router/supergraph.graphql -c router/router.yaml
```

Smoke test:

```bash
./scripts/smoke-test.sh
```

The smoke test is self-contained and should use `scripts/start.sh` and `scripts/stop.sh`.

Stop background services:

```bash
./scripts/stop.sh
```

## Ports

- `user-service`: `8081`
- `post-service`: `8082`
- Router GraphQL endpoint: `4000`
- Router health check: `8088/health`

## Implementation notes

- `user-service` should remain the source of truth for `User.name` and `User.username`
- `post-service` should only expose the federated `User` key it knows (`id`)
- Keep Router assets in `router/`
- Do not commit machine-specific temp files or process logs
- Prefer explicit operation adapter names for GraphQL entrypoints:
  - queries: `<Verb><Subject>Query`
  - mutations: `<Verb><Subject>Mutation`
  - prefer names like `ListPostsQuery` and `GetPostByIdQuery` over generic names like `PostQuery` or `PostsQuery`
- Organize GraphQL code by operation:
  - put each query or mutation in its own package
  - keep operation-specific code near that operation
  - put reused domain, federation, and db helpers in a `shared` package
  - use `snake_case` package names for operation packages, e.g. `list_posts`, `get_post_by_id`

## When changing federation behavior

If you modify schemas or entity ownership:

1. update the relevant Kotlin types and resolvers
2. re-compose `router/supergraph.graphql`
3. verify the federated query through Router
4. update docs if the workflow changed
