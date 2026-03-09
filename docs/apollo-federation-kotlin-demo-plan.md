# Apollo Federation Kotlin Demo — Implementation Plan

```markdown
TODO_PLAN:
  objective: Build a minimal monorepo demo with two independent Kotlin subgraph services (user-service and post-service) using Ktor + graphql-kotlin, composed by Apollo Router into a single federated GraphQL API.
  assumptions:
    - The repo will use a Gradle multi-module build.
    - Both services will use in-memory seed data; no database is needed for v1.
    - Apollo Federation v2 is the target unless graphql-kotlin compatibility forces a minor adjustment.
    - Apollo Router and Rover can be installed locally or run via downloadable binaries.
  constraints:
    - Keep the demo intentionally small and easy to run locally.
    - Avoid service-to-service HTTP calls between subgraphs.
    - Focus on one federated relationship: Post.author -> User.
    - Prefer clear, inspectable code over production-grade infrastructure.

  todos:
    - id: T1
      title: Establish the monorepo skeleton and shared build configuration
      priority: P0
      effort: M
      depends_on: []
      done_when:
        - The root Gradle build recognizes user-service and post-service modules.
        - A developer can see the intended project layout for both subgraphs and router assets.
      subtodos:
        - id: T1.1
          task: Create root build files and register Gradle modules for user-service and post-service.
          files: [settings.gradle.kts, build.gradle.kts]
          depends_on: []
          verify:
            - Run `./gradlew projects` and confirm both modules are listed.
          risk: Missing plugin or repository setup may block all later tasks.
          fallback: Start with plain Kotlin/JVM modules first, then add framework plugins incrementally.
        - id: T1.2
          task: Create initial directory structure for both services and a router directory for composition assets.
          files: [user-service/, post-service/, router/]
          depends_on: [T1.1]
          verify:
            - Confirm the directories exist and follow a standard Gradle/Kotlin layout.
        - id: T1.3
          task: Add shared version/property management for Kotlin, Ktor, and graphql-kotlin dependencies.
          files: [gradle.properties, build.gradle.kts]
          depends_on: [T1.1]
          verify:
            - Run `./gradlew help` successfully.
          risk: Version mismatch between Ktor and graphql-kotlin federation support.
          fallback: Pin versions known to work together and document them in README or comments.

    - id: T2
      title: Implement user-service as the owning subgraph for User
      priority: P0
      effort: M
      depends_on: [T1]
      done_when:
        - user-service starts locally and exposes a GraphQL endpoint.
        - The generated schema includes federated User ownership with a key on id.
        - Querying users works against in-memory data.
      subtodos:
        - id: T2.1
          task: Add Ktor and graphql-kotlin dependencies and configure the user-service application entrypoint.
          files: [user-service/build.gradle.kts, user-service/src/main/kotlin/.../Application.kt]
          depends_on: [T1]
          verify:
            - Run `./gradlew :user-service:run` and confirm the app starts on the intended port.
        - id: T2.2
          task: Create the User GraphQL model, query resolver, and in-memory user repository/seed data.
          files: [user-service/src/main/kotlin/.../User.kt, user-service/src/main/kotlin/.../UserQuery.kt, user-service/src/main/kotlin/.../UserRepository.kt]
          depends_on: [T2.1]
          verify:
            - Send a GraphQL query for `users` and confirm sample data is returned.
        - id: T2.3
          task: Enable federation annotations/configuration so User is exposed as an entity with `@key(fields: "id")`.
          files: [user-service/src/main/kotlin/.../User.kt, user-service/src/main/kotlin/.../GraphQLConfig.kt]
          depends_on: [T2.2]
          verify:
            - Inspect the SDL or federation endpoint and confirm User has the expected federation directive.
          risk: Federation wiring in graphql-kotlin may differ by version.
          fallback: Follow the library’s federation module conventions and adjust to the supported annotation style.
        - id: T2.4
          task: Implement entity resolution for federated User references by id.
          files: [user-service/src/main/kotlin/.../UserEntityResolver.kt]
          depends_on: [T2.3]
          verify:
            - Confirm the service can resolve `_entities` requests for User representations.

    - id: T3
      title: Implement post-service as the owning subgraph for Post with a federated User reference
      priority: P0
      effort: M
      depends_on: [T1]
      done_when:
        - post-service starts locally and exposes a GraphQL endpoint.
        - Querying posts works against in-memory data.
        - `Post.author` returns a federated User reference based on authorId.
      subtodos:
        - id: T3.1
          task: Add Ktor and graphql-kotlin dependencies and configure the post-service application entrypoint.
          files: [post-service/build.gradle.kts, post-service/src/main/kotlin/.../Application.kt]
          depends_on: [T1]
          verify:
            - Run `./gradlew :post-service:run` and confirm the app starts on the intended port.
        - id: T3.2
          task: Create the Post GraphQL model, query resolver, and in-memory post repository/seed data including authorId.
          files: [post-service/src/main/kotlin/.../Post.kt, post-service/src/main/kotlin/.../PostQuery.kt, post-service/src/main/kotlin/.../PostRepository.kt]
          depends_on: [T3.1]
          verify:
            - Send a GraphQL query for `posts` and confirm sample post data is returned.
        - id: T3.3
          task: Define the User reference type in post-service with a federation key on id.
          files: [post-service/src/main/kotlin/.../UserReference.kt]
          depends_on: [T3.1]
          verify:
            - Inspect the SDL and confirm a federated User type/reference exists.
        - id: T3.4
          task: Implement `Post.author` so it maps each post’s authorId into a User reference object instead of calling user-service.
          files: [post-service/src/main/kotlin/.../Post.kt, post-service/src/main/kotlin/.../PostResolver.kt]
          depends_on: [T3.2, T3.3]
          verify:
            - Query `posts { id title author { id } }` directly against post-service and confirm author ids are returned.
          risk: graphql-kotlin schema generation may require field resolvers instead of computed properties.
          fallback: Move author resolution into an explicit resolver class.

    - id: T4
      title: Make both subgraphs discoverable and composable by Apollo Router
      priority: P0
      effort: M
      depends_on: [T2, T3]
      done_when:
        - Router composition config exists for both subgraphs.
        - Rover can compose a valid supergraph schema from the two local services.
      subtodos:
        - id: T4.1
          task: Assign stable local ports and document each service’s GraphQL endpoint.
          files: [user-service/src/main/resources/application.conf, post-service/src/main/resources/application.conf, README.md]
          depends_on: [T2, T3]
          verify:
            - Confirm user-service and post-service are reachable on their documented ports.
        - id: T4.2
          task: Create router composition config referencing both local subgraph URLs.
          files: [router/supergraph.yaml]
          depends_on: [T4.1]
          verify:
            - Review the file and confirm both subgraphs are declared with correct routing URLs.
        - id: T4.3
          task: Compose the supergraph schema using Rover and store the output in the router directory.
          files: [router/supergraph.graphql]
          depends_on: [T4.2]
          verify:
            - Run `rover supergraph compose --config router/supergraph.yaml > router/supergraph.graphql` successfully.
          risk: Composition may fail if federation annotations or entity definitions do not align.
          fallback: Compare generated SDL from both services and fix ownership/reference mismatches.

    - id: T5
      title: Configure and run Apollo Router locally
      priority: P0
      effort: S
      depends_on: [T4]
      done_when:
        - Apollo Router starts using the generated supergraph schema.
        - A client can send one request to Router and reach both subgraphs through federation.
      subtodos:
        - id: T5.1
          task: Add router runtime configuration for local development.
          files: [router/router.yaml]
          depends_on: [T4.3]
          verify:
            - Review the config and confirm the supergraph file path and local listen address are correct.
        - id: T5.2
          task: Start Apollo Router against the composed supergraph schema.
          files: [router/router.yaml, router/supergraph.graphql]
          depends_on: [T5.1]
          verify:
            - Run the router startup command and confirm it serves on the expected port.
        - id: T5.3
          task: Execute a federated query through Router that fetches posts and nested author fields from user-service.
          files: [router/]
          depends_on: [T5.2]
          verify:
            - Query `posts { id title author { id name username } }` against Router and confirm the merged response is correct.

    - id: T6
      title: Add minimal automated verification for both subgraphs and the federation contract
      priority: P1
      effort: M
      depends_on: [T2, T3, T5]
      done_when:
        - Both services have at least basic tests for their local query behavior.
        - There is a repeatable verification path for the federated flow.
      subtodos:
        - id: T6.1
          task: Add unit or lightweight integration tests for user-service queries and entity resolution.
          files: [user-service/src/test/kotlin/...]
          depends_on: [T2]
          verify:
            - Run `./gradlew :user-service:test` successfully.
        - id: T6.2
          task: Add unit or lightweight integration tests for post-service queries and author reference mapping.
          files: [post-service/src/test/kotlin/...]
          depends_on: [T3]
          verify:
            - Run `./gradlew :post-service:test` successfully.
        - id: T6.3
          task: Add a documented manual federation smoke test or script that validates the end-to-end Router query.
          files: [README.md, scripts/smoke-test.sh]
          depends_on: [T5]
          verify:
            - Run the smoke test and confirm it exits successfully after checking the federated query response.
          risk: Full end-to-end automation may be too heavy for a minimal demo.
          fallback: Keep subgraph tests automated and document a manual Router verification sequence.

    - id: T7
      title: Document local setup, run order, and demo queries
      priority: P1
      effort: S
      depends_on: [T5]
      done_when:
        - A new developer can run the demo from the README without tribal knowledge.
        - The README explains what federation behavior the demo is proving.
      subtodos:
        - id: T7.1
          task: Write setup prerequisites for Java, Gradle, Rover, and Apollo Router.
          files: [README.md]
          depends_on: [T5]
          verify:
            - Review the README and confirm all required tools are listed.
        - id: T7.2
          task: Document the exact startup sequence for both services, composition, and Router.
          files: [README.md]
          depends_on: [T5]
          verify:
            - Follow the steps from a clean terminal session and confirm the system starts correctly.
        - id: T7.3
          task: Add example GraphQL queries for user-only, post-only, and federated post-author flows.
          files: [README.md]
          depends_on: [T5]
          verify:
            - Execute the documented queries and confirm they behave as described.

    - id: T8
      title: Optional polish for demo ergonomics
      priority: P2
      effort: S
      depends_on: [T7]
      done_when:
        - The demo is easier to start and explain, but no extra business complexity is introduced.
      subtodos:
        - id: T8.1
          task: Add convenience scripts or Gradle tasks to start subgraphs and compose the supergraph.
          files: [scripts/, build.gradle.kts, README.md]
          depends_on: [T7]
          verify:
            - Run the helper command/script and confirm it performs the documented action.
        - id: T8.2
          task: Add a simple architecture diagram showing subgraph ownership and Router composition.
          files: [README.md, docs/]
          depends_on: [T7]
          verify:
            - Review the diagram and confirm it matches the actual implementation.

  execution_order:
    - [T1]
    - [T2, T3]
    - [T4]
    - [T5]
    - [T6, T7]
    - [T8]

  final_checks:
    - Run `./gradlew clean test` and confirm all module tests pass.
    - Start user-service and post-service, compose the supergraph, and start Apollo Router successfully.
    - Execute a federated query through Router that resolves `Post.author.name` from user-service.
    - Confirm the README contains setup instructions, run commands, and sample queries.
```

## Suggested v1 delivery milestone

The smallest meaningful milestone is complete once all of the following are true:

1. `user-service` serves `User` data as a federated entity.
2. `post-service` serves `Post` data and returns `User(id)` references for `author`.
3. Apollo Router composes both subgraphs without schema errors.
4. A single Router query returns posts with nested user fields resolved across subgraphs.

## Suggested defaults

- `user-service` port: `8081`
- `post-service` port: `8082`
- Apollo Router port: `4000`
- Seed users: 2-3 records
- Seed posts: 3-5 records referencing existing user ids

## Recommended first end-to-end query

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
