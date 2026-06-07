# springboot-4-pocs

Coleção de POCs (provas de conceito) das novidades do **Spring Boot 4** / **Spring Framework 7**, organizadas como projeto Maven multi-módulo — um módulo por funcionalidade/artigo.

- **Spring Boot:** 4.0.6
- **Java:** 21+

## Módulos

| Módulo | Funcionalidade | Detalhes |
|---|---|---|
| [`api-versioning`](api-versioning) | Versionamento de API nativo | [README](api-versioning/README.md) · [Artigo](api-versioning/ARTICLE.md) |

> Novos módulos serão adicionados conforme novos artigos forem publicados.

## Como rodar

Cada módulo é uma aplicação Spring Boot independente. A partir da raiz:

```bash
# compila tudo
mvn clean compile

# roda um módulo específico (porta 8080)
mvn -pl api-versioning spring-boot:run
```

## Requisitos

- JDK 21 ou superior
- Maven 3.9+
