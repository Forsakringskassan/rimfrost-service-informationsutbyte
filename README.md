# rimfrost-service-informationsutbyte

Quarkus service that implements the Informationsutbyte API from
[rimfrost-service-informationsutbyte-openapi](https://github.com/Forsakringskassan/rimfrost-service-informationsutbyte-openapi)
(`se.fk.rimfrost.informationsutbyte:rimfrost-service-informationsutbyte-openapi-jaxrs-spec`) and passes every
operation on to Informationsregistrering through `rimfrost-adapter-informationsregistrering`. The service stores
nothing itself.

## Endpoints

| Method | Path | Passed on as |
|--------|------|--------------|
| GET    | `/individ/{id}` | `readIndivid` |
| POST   | `/individ/{individId}/inkomst` | `createInkomst`. Periodiseringar are added with POST periodisering. Returns 201. |
| PATCH  | `/individ/{individId}/inkomst/{inkomstId}` | `updateInkomst`. Only the fields sent are changed. |
| POST   | `/individ/{individId}/inkomst/{inkomstId}/periodisering` | `createPeriodisering`. Returns 201. |
| PATCH  | `/individ/{individId}/inkomst/{inkomstId}/periodisering/{periodiseringId}` | `updatePeriodisering`. Only the fields sent are changed. |

Informationsregistrering's 404 and 400 are passed through. If it cannot be reached the answer is 503, and any other
error gives 500.

## Informationsutbyteshändelse

Every POST and PATCH passes on an informationsutbyteshändelse built from:

| Field | Source |
|-------|--------|
| `uppgiftslamnandeTypId`, `kanaltypId`, `orsak` | The request |
| `mottagare` | The id of the individ that the individ service (`rimfrost-adapter-individ`) finds for the identity (`typId` and `varde`) that the identity service (`rimfrost-adapter-identity`) resolves from the request's `Authorization` header. The `typId` must be a UUID, otherwise 500 |
| `handelsestatus` | Config `informationsutbyte.handelsestatus` |
| `id`, `externreferensId` | A new random UUID per call |
| `handelsedatum` | The time of the call |

A missing `Authorization` header, or one the identity service rejects, gives 401. An unavailable identity service
gives 503. An identity the individ service does not know gives 403, and an unreachable individ service gives 503.

## Configuration

| Property | Default |
|----------|---------|
| `informationsregistrering.api.base-url` | `http://rimfrost-k8s-informationsregistrering:8080` |
| `quarkus.rest-client.identity-api.url` | `http://rimfrost-k8s-identity:8080` |
| `individ.api.base-url` | `http://rimfrost-k8s-individ:8080` |
| `informationsutbyte.handelsestatus` | None outside dev and test; the service does not start without it (env `INFORMATIONSUTBYTE_HANDELSESTATUS`) |

## Build

```shell
./mvnw -s settings.xml verify
```

Resolving the OpenAPI artifact from GitHub Packages needs `GITHUB_ACTOR` and `GITHUB_TOKEN` in the environment.
