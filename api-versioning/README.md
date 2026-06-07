# API Versioning — Spring Boot 4 / Spring Framework 7

Exemplo mínimo do **versionamento de API nativo**, uma das novidades do Spring
Framework 7 (Spring Boot 4). O mesmo endpoint responde de formas diferentes
conforme a versão pedida pelo cliente — sem URLs duplicadas (`/v1`, `/v2`) nem
lógica manual de leitura de header.

> Antes do Spring 7 não existia suporte nativo: você versionava na unha (paths
> separados, `produces` com media type custom, ou lendo o header você mesmo).
> Agora é declarativo, via o atributo `version`.

## Como funciona

São só duas peças:

### 1. Declarar a versão no controller

O atributo `version` do `@GetMapping` (e demais `@*Mapping`) diferencia dois
handlers que compartilham o **mesmo path**:

```java
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @GetMapping(path = "/{id}", version = "1.0")
    public Product getV1(@PathVariable Long id) {
        return new Product(id, "Notebook Pro", 7999.90);
    }

    @GetMapping(path = "/{id}", version = "2.0")
    public ProductV2 getV2(@PathVariable Long id) {
        return new ProductV2(id, "Notebook Pro", 7999.90,
                "BRL", "Eletrônicos", List.of("16GB RAM", "512GB SSD", "Tela 14\""));
    }
}
```

### 2. Configurar de onde a versão é lida

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer
                .useRequestHeader("X-API-Version")   // de onde a versão é lida
                .addSupportedVersions("1.0", "2.0")  // versões válidas
                .setDefaultVersion("1.0")            // usada quando não vem versão
                .setVersionRequired(false);          // não obriga o cliente a mandar versão
    }
}
```

### Estratégias de resolução

Trocar a estratégia é uma linha — sem tocar nos controllers:

| Estratégia            | Configuração                                   | Cliente envia                       |
|-----------------------|------------------------------------------------|-------------------------------------|
| Header (este exemplo) | `useRequestHeader("X-API-Version")`            | `X-API-Version: 2.0`                |
| Query param           | `useQueryParam("version")`                     | `/api/products/42?version=2.0`      |
| Segmento de path      | `usePathSegment(0)`                            | `/2.0/api/products/42`              |
| Media type            | `useMediaTypeParameter(APPLICATION_JSON, "v")` | `Accept: application/json;v=2.0`    |

## Rodando

Requisitos: **Java 21+** e Maven. A aplicação sobe na porta **8080**.

```bash
# a partir da raiz do repositório
mvn -pl api-versioning spring-boot:run
```

## Testando

```bash
# versão default (1.0) — sem header → resposta enxuta
curl http://localhost:8080/api/products/42
# {"id":42,"name":"Notebook Pro","price":7999.9}

# versão 1.0 explícita
curl -H "X-API-Version: 1.0" http://localhost:8080/api/products/42
# {"id":42,"name":"Notebook Pro","price":7999.9}

# versão 2.0 — resposta enriquecida (novos campos)
curl -H "X-API-Version: 2.0" http://localhost:8080/api/products/42
# {"id":42,"name":"Notebook Pro","price":7999.9,"currency":"BRL",
#  "category":"Eletrônicos","specs":["16GB RAM","512GB SSD","Tela 14\""]}
```

## Estrutura

```
api-versioning/
├── pom.xml
└── src/main/
    ├── java/org/example/
    │   ├── Application.java
    │   ├── HelloController.java          # página inicial com os exemplos
    │   ├── config/WebConfig.java         # configuração do versionamento
    │   └── product/
    │       ├── Product.java              # payload v1
    │       ├── ProductV2.java            # payload v2 (enriquecido)
    │       └── ProductController.java    # mesmo path, versions 1.0 e 2.0
    └── resources/application.yml         # server.port: 8080
```

## Versões usadas

- Spring Boot **4.0.6** (Spring Framework **7.0.7**)
- Java **21**
