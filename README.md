# Land Routing Service

REST service that returns the shortest land route between two countries (cca3 codes).

## Run

With Maven:

```bash
mvn spring-boot:run
```

With Docker:

```bash
docker compose up --build
```

Server listens on `http://localhost:8080`.

## Use

```bash
curl http://localhost:8080/routing/CZE/ITA
# {"route":["CZE","AUT","ITA"]}

curl http://localhost:8080/routing/PRT/CHN
# {"route":["PRT","ESP","FRA","DEU","POL","RUS","CHN"]}

curl -i http://localhost:8080/routing/CZE/USA
# HTTP/1.1 400 Bad Request
# {"error":"No land route between CZE and USA"}
```

## Test

```bash
mvn test
```
