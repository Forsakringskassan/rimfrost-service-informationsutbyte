# rimfrost-service-informationsutbyte

Quarkus mock service that implements the Informationsutbyte API from
[rimfrost-service-informationsutbyte-openapi](https://github.com/Forsakringskassan/rimfrost-service-informationsutbyte-openapi)
(`se.fk.rimfrost.informationsutbyte:rimfrost-service-informationsutbyte-openapi-jaxrs-spec`).

## Endpoints

| Method | Path            | Description |
|--------|-----------------|-------------|
| POST   | `/individ/sok`  | Find an individ by identifier (`Idtyp`). Matches `varde` against the personnummer. Returns 404 if none is found. |
| GET    | `/individ/{id}` | Get an individ. Returns 404 if the id is unknown. |
| PUT    | `/individ/{id}` | Create or update an individ and register the informationsutbyteshändelse that caused the update. `individ.id` must equal `id` in the path, otherwise 400. Returns 409 if the personnummer already belongs to another individ. |

Data is held in memory and is lost when the service restarts.

## Build

```shell
./mvnw -s settings.xml verify
```

Resolving the OpenAPI artifact from GitHub Packages needs `GITHUB_ACTOR` and `GITHUB_TOKEN` in the environment.
