# a5-cache — Cached Product Service (Assignment 6)

Spring Boot 3 (Java 17) product API with Spring Cache + Caffeine, packaged with Docker.

- **Student:** George Mourad Morris (22P0114)
- **GitHub repo:** https://github.com/<GITHUB_USERNAME>/a5-cache
- **Docker Hub repo (private):** https://hub.docker.com/r/<DOCKERHUB_USERNAME>/a5-cache

## API
| Method | Path | Behavior |
|---|---|---|
| GET | `/products/{id}` | Cached (`@Cacheable`); 404 if not found |
| PUT | `/products/{id}` | Updates DB and cache (`@CachePut`) |
| DELETE | `/products/{id}` | Deletes and evicts cache (`@CacheEvict`) |

The "database" is an in-memory map of 3 products; every access sleeps 2 s and prints `DB hit`.
Cache: Caffeine, max 100 entries, TTL = `CACHE_TTL` seconds (default 30).

## Build & run
```bash
mvn clean package -DskipTests
docker build -t <DOCKERHUB_USERNAME>/a5-cache:1.0 .

docker run -d --name p1 -p 9090:8080 -e CACHE_TTL=10 <DOCKERHUB_USERNAME>/a5-cache:1.0
docker run -d --name p2 -p 9091:8080 <DOCKERHUB_USERNAME>/a5-cache:1.0
docker ps
```

## Quick test
```bash
curl -i localhost:9090/products/1          # DB hit (2 s)
curl -i localhost:9090/products/1          # instant, no DB hit
curl -X PUT localhost:9090/products/1 -H "Content-Type: application/json" -d '{"name":"Gaming Laptop","price":30000}'
curl -i localhost:9090/products/1          # new data, no DB hit
curl -i -X DELETE localhost:9090/products/1
curl -i localhost:9090/products/1          # 404
docker logs p1
```

## Publish
```bash
docker login
docker push <DOCKERHUB_USERNAME>/a5-cache:1.0
```
