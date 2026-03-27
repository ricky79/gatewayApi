# Gateway API — Quarkus

API Gateway generico basato su Quarkus che fa da proxy verso servizi backend.
Le route sono configurabili tramite `application.properties`, **senza modificare il codice Java**.

## Architettura

```
Client → localhost:9000/{servizio}/...  →  GatewayResource  →  backend configurato
```

Il gateway:
- Risolve il primo segmento del path (`/{servizio}`) come chiave di routing
- Inoltra la chiamata al backend corrispondente, inclusi sub-path, query string, header e body
- Restituisce la risposta del backend al client inalterata (status code, header, body)

## Configurazione delle route

Le route si configurano in `src/main/resources/application.properties`:

```properties
# Porta su cui ascolta il gateway
quarkus.http.port=9000

# Mappa delle route: gateway.routes.<servizio>=<url backend>
gateway.routes.strumenti=http://localhost:9001/api/v1/strumenti
gateway.routes.utenti=http://localhost:9001/api/v1/utenti
```

### Aggiungere un nuovo servizio

Aggiungere una sola riga in `application.properties`, nessuna modifica al codice Java:

```properties
gateway.routes.ordini=http://localhost:9002/api/v1/ordini
```

Da questo momento il gateway risponde su `localhost:9000/ordini` e inoltra al backend.

## Metodi HTTP supportati

| Metodo   | Esempio chiamata al gateway          | Inoltrato a                              |
|----------|--------------------------------------|------------------------------------------|
| `GET`    | `GET /strumenti`                     | `GET {backend}/strumenti`                |
| `GET`    | `GET /strumenti/42`                  | `GET {backend}/strumenti/42`             |
| `GET`    | `GET /strumenti?page=1&size=10`      | `GET {backend}/strumenti?page=1&size=10` |
| `POST`   | `POST /strumenti`                    | `POST {backend}/strumenti`               |
| `PUT`    | `PUT /strumenti/42`                  | `PUT {backend}/strumenti/42`             |
| `PATCH`  | `PATCH /strumenti/42`                | `PATCH {backend}/strumenti/42`           |
| `DELETE` | `DELETE /strumenti/42`               | `DELETE {backend}/strumenti/42`          |

## Cosa viene propagato

- Metodo HTTP
- Sub-path (es. `/strumenti/42/dettagli`)
- Query string (es. `?page=1&size=10`)
- Header della richiesta (esclusi `Host`, `Content-Length`, `Connection`, `Transfer-Encoding`)
- Body della richiesta (POST, PUT, PATCH)
- Status code della risposta backend
- Header della risposta backend
- Body della risposta backend

## Struttura del progetto

```
src/
└── main/
    ├── java/it/example/gateway/
    │   └── GatewayResource.java   ← proxy generico (non modificare per aggiungere servizi)
    └── resources/
        └── application.properties ← configurazione porta e route
```

## Avvio

### Modalità sviluppo (hot reload)

```shell
./mvnw quarkus:dev
```

oppure con Quarkus CLI:

```shell
quarkus dev
```

### Build e avvio in produzione

```shell
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

### Build uber-jar

```shell
./mvnw package -Dquarkus.package.jar.type=uber-jar
java -jar target/*-runner.jar
```

### Build nativa (richiede GraalVM)

```shell
./mvnw package -Dnative
./target/gateway-1.0.0-runner
```

Build nativa senza GraalVM locale (usa Docker):

```shell
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

## Risposta in caso di route non trovata

Se il servizio richiesto non e configurato, il gateway risponde con `404`:

```json
{ "error": "Nessuna route configurata per: <servizio>" }
```

## Requisiti

- Java 17+
- Maven (o usare `./mvnw` incluso nel progetto)
- Quarkus 3.x

## Logging

Il gateway logga automaticamente ogni richiesta e risposta JSON.

**Formato log:**
```
>>> POST http://localhost:9001/api/v1/strumenti
    Request body: {"nome":"Chitarra","categoria":"corde"}
<<< 201
    Response body: {"id":42,"nome":"Chitarra","categoria":"corde"}
```

- `>>>` richiesta inoltrata al backend (metodo + URL)
- `<<<` risposta ricevuta dal backend (status code)
- Il body viene loggato **solo se il Content-Type è `application/json`**

### Livello di log configurabile

In `application.properties`:
```properties
# Solo request/response summary (default)
quarkus.log.category."it.example.gateway".level=INFO

# Disabilita il logging del gateway
quarkus.log.category."it.example.gateway".level=WARN
```
