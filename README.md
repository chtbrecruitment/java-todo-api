# Java Todo API Exercise

## Goal

Complete the provided Java 17 and Spring Boot project to build a small HTTP API
for managing todos. Store data in memory; no external database or account setup
is required. The API should expose the same todo resource shape and common
endpoints as JSONPlaceholder.

## Todo resource

Each todo has this JSON shape:

```json
{
  "userId": 1,
  "id": 1,
  "title": "delectus aut autem",
  "completed": false
}
```

- `userId` and `id` are integers.
- `title` is a string.
- `completed` is a boolean.

## Requirements

1. Use the provided Spring Boot application and project structure.
2. Keep todos in an in-memory store. Seed it with at least three useful sample
   todos: at least two for `userId` 1 and one for `userId` 2. Changes need only
   last for the lifetime of the running process.
3. Implement these endpoints:

   | Method | Path | Behavior |
   | --- | --- | --- |
   | `GET` | `/todos` | Return all todos as a JSON array. |
   | `GET` | `/todos?userId=1` | Return todos for the specified user. |
   | `GET` | `/todos/{id}` | Return one todo. |
   | `POST` | `/todos` | Create a todo and return it, including its generated `id`. |
   | `PUT` | `/todos/{id}` | Replace an existing todo and return the updated todo. |
   | `PATCH` | `/todos/{id}` | Update the supplied fields and return the updated todo. |
   | `DELETE` | `/todos/{id}` | Delete an existing todo. |

4. Accept and return JSON with the resource shape above. Generate unique IDs;
   clients should not need to choose an ID when creating a todo. Create and
   replace requests require a positive `userId`, a non-blank `title`, and a
   `completed` boolean; validate any supplied fields in patch requests.
5. Use these status codes: `200` for successful reads and updates, `201` for
   creation, `204` for deletion, `400` for invalid input, and `404` when a todo
   does not exist. Keep error responses consistent and understandable.
6. Preserve the local-development CORS configuration in the starter, or update
   it if you change the API's port or local client origins.
7. Use the supplied acceptance tests to verify the API. Add further tests if
   needed, and do not remove or disable the acceptance tests. The task is
   complete only when `./mvnw test` passes.
8. Add pagination to the collection endpoint, `GET /todos`:
   - Support JSONPlaceholder-style `_page` and `_limit` query parameters.
   - If either parameter is supplied, default the omitted parameter to page `1`
     and limit `10`. If neither is supplied, preserve the current behavior and
     return the full matching collection.
   - Order todos by ascending `id`. Keep the response as a JSON array and
     include an `X-Total-Count` header with the number of matching todos before
     pagination, including when pagination parameters are omitted.
   - Apply pagination after filtering by `userId`. A page beyond the available
     results returns an empty array.
   - Reject non-positive or non-integer pagination values with `400 Bad
     Request`.
   - Do not paginate `GET /todos/{id}`, which returns a single todo.

## Project starter

The starter includes the Spring Boot application, Maven Wrapper, todo model and
request types, and controller routes. The service methods intentionally return
`501 Not Implemented`; replace these stubs with an in-memory implementation.
The application can start before the exercise is complete, and the API routes
are available at `http://localhost:8080`. The acceptance tests are expected to
fail until the required behavior is implemented.

### Prerequisites

- Java 17 or newer

### Run the application

```sh
./mvnw spring-boot:run
```

On Windows, run `mvnw.cmd spring-boot:run`.

### Run tests

```sh
./mvnw test
```

The acceptance suite in `TodoApiAcceptanceTests` checks seeded data, response
shape and ordering, filtering without mutating the collection, item lookup,
CRUD and generated IDs, missing IDs, invalid input, local CORS, pagination
defaults and boundaries, and pagination combined with filtering. Keep the tests
enabled and make the full suite pass before considering the task complete.

## Acceptance checklist

- `GET /todos` returns an ID-ordered JSON array of todos with the documented
  fields.
- Filtering by `userId` returns only matching todos.
- Create, read, update, and delete operations work against the in-memory store.
- `GET /todos` supports pagination, reports the unpaginated total, and combines
  pagination with `userId` filtering.
- Invalid requests and unknown IDs produce appropriate HTTP responses.
- The application and tests run using the commands above.

## Optional extensions

- Support filtering by `completed`.
- Add sorting.
- Add API documentation.
