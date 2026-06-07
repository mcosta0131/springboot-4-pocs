# API Versioning no Spring Boot 4: do workaround ao suporte nativo

Se você já trabalhou em uma API REST que precisava evoluir sem quebrar os clientes existentes, sabe bem a dor de cabeça que é gerenciar versões. Por muito tempo, a comunidade Spring resolveu isso com soluções caseiras — interceptors customizados, anotações próprias, convenções de URL. No Spring Boot 4, isso finalmente mudou.

Neste artigo você vai entender o que é versionamento de API, por que ele importa, como era feito antes no Spring Boot 3 e como o Spring Boot 4 (com o Spring Framework 7 por baixo) resolve isso de forma nativa e declarativa.

---

## Por que versionar uma API?

Imagine que você tem uma API em produção consumida por dezenas de clientes — aplicações mobile, frontends web, parceiros externos. Um dia, você precisa mudar o contrato de um endpoint: enriquecer a resposta com novos campos, remover um atributo ou alterar a estrutura retornada.

Se você simplesmente alterar o endpoint existente, todos os clientes que dependem do formato antigo quebram. A solução é manter a versão antiga funcionando enquanto a nova é adotada gradualmente. É exatamente aí que entra o **API Versioning**.

As estratégias mais comuns são:

- **URL path (path segment)**: `/api/v1/products` e `/api/v2/products`
- **Query parameter**: `/api/products?version=2.0`
- **Header customizado**: `X-API-Version: 2.0`
- **Media type (Content Negotiation)**: `Accept: application/json;version=2.0`

---

## Como era no Spring Boot 3 (e antes)

No Spring Boot 3, não havia suporte nativo para versionamento de API. Expressar versões via path, header ou media type sempre foi possível com as anotações existentes, mas o Spring nunca tinha oferecido uma abstração oficial — cada time montava a sua. Os desenvolvedores precisavam implementar manualmente, e cada abordagem tinha suas limitações.

### Abordagem mais comum: prefixo na URL

A solução mais simples era duplicar os controllers ou usar prefixos no `@RequestMapping`:

```java
// Versão 1
@RestController
@RequestMapping("/api/v1/products")
public class ProductV1Controller {
    @GetMapping("/{id}")
    public ProductV1Response buscar(@PathVariable Long id) {
        // retorna resposta no formato v1
    }
}

// Versão 2
@RestController
@RequestMapping("/api/v2/products")
public class ProductV2Controller {
    @GetMapping("/{id}")
    public ProductV2Response buscar(@PathVariable Long id) {
        // retorna resposta no formato v2
    }
}
```

Funciona, mas gera duplicação de código e dificulta a manutenção conforme o número de versões cresce.

### Abordagem via Header com mapeamento customizado

Para quem queria versionamento por header sem poluir a URL, era necessário criar a própria anotação (`@ApiVersion`, por exemplo), uma `RequestCondition` customizada e registrar tudo através de um `RequestMappingHandlerMapping` próprio. Era muito boilerplate para algo tão comum — e, pior, cada projeto resolvia de um jeito diferente, criando inconsistência entre equipes.

---

## Spring Boot 4: suporte nativo ao API Versioning

O Spring Boot 4, construído sobre o **Spring Framework 7**, introduziu suporte de primeira classe para versionamento de API. A ideia central é simples e elegante: em vez de uma anotação separada, o versionamento virou um **atributo `version`** dentro do próprio `@RequestMapping` (e variantes como `@GetMapping`, `@PostMapping`, etc.).

### Os dois contratos de resposta

Para o exemplo, temos um produto representado em duas versões. A v1 é enxuta; a v2 evolui o contrato adicionando novos campos — sem quebrar quem ainda consome a v1:

```java
// v1 — formato original, enxuto
public record Product(Long id, String name, double price) {}

// v2 — formato enriquecido
public record ProductV2(
        Long id,
        String name,
        double price,
        String currency,
        String category,
        List<String> specs) {}
```

### Versionando dentro do controller

Agora você mantém múltiplas versões do mesmo endpoint **no mesmo controller**, sem duplicar classes nem prefixar URLs:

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
        return new ProductV2(
                id, "Notebook Pro", 7999.90,
                "BRL", "Eletrônicos", List.of("16GB RAM", "512GB SSD", "Tela 14\""));
    }
}
```

Mesma URL, versões diferentes → handlers diferentes. O roteamento acontece automaticamente com base na versão informada pelo cliente.

### Configurando como a versão é resolvida

O framework precisa saber **onde** procurar a versão na requisição. Isso é feito de duas formas: via Java (`ApiVersionConfigurer`) ou via propriedades (`application.properties`/`application.yml`). Você escolhe uma das duas — não as misture, pois gera conflito.

**Opção 1 — Configuração via Java (recomendada):**

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer
                .useRequestHeader("X-API-Version")   // estratégia por header
                .addSupportedVersions("1.0", "2.0")
                .setDefaultVersion("1.0")            // usada quando o cliente não envia versão
                .setVersionRequired(false);          // não obriga o cliente a enviar versão
    }
}
```

Para trocar a estratégia, basta trocar o método:

- `.usePathSegment(1)` — versão no path (ex: `/api/v1/products`), pelo índice do segmento (0-based)
- `.useRequestHeader("X-API-Version")` — versão no header
- `.useQueryParam("version")` — versão na query string
- `.useMediaTypeParameter(MediaType.APPLICATION_JSON, "version")` — via content negotiation

**Opção 2 — Configuração via properties:**

```properties
# Versões suportadas e versão padrão
spring.mvc.apiversion.supported=1.0,2.0
spring.mvc.apiversion.default=1.0

# Escolha UMA estratégia:
spring.mvc.apiversion.use.header=X-API-Version
# spring.mvc.apiversion.use.path-segment=1
# spring.mvc.apiversion.use.query-parameter=version
# spring.mvc.apiversion.use.media-type-parameter[application/json]=version
```

> **Atenção:** se você configurar via properties, remova o método `configureApiVersioning` da sua classe Java para evitar conflito. Use uma abordagem ou outra, nunca as duas.

### Exemplo com estratégia por header

Com `useRequestHeader("X-API-Version")`, o cliente faz:

```http
GET /api/products/42
X-API-Version: 1.0
```

E recebe a resposta no formato v1. Mudando o header para `2.0`, recebe a v2:

```bash
# versão 1.0 → resposta enxuta
curl -H "X-API-Version: 1.0" http://localhost:8080/api/products/42
# {"id":42,"name":"Notebook Pro","price":7999.9}

# versão 2.0 → resposta enriquecida
curl -H "X-API-Version: 2.0" http://localhost:8080/api/products/42
# {"id":42,"name":"Notebook Pro","price":7999.9,"currency":"BRL",
#  "category":"Eletrônicos","specs":["16GB RAM","512GB SSD","Tela 14\""]}
```

### Exemplo com estratégia por path segment

Com `usePathSegment(1)`, as URLs ficam:

```
GET /api/v1/products/42
GET /api/v2/products/42
```

Nesse caso, o segmento que carrega a versão precisa ser declarado como uma URI variable no mapeamento (ex.: `/api/{version}/products`), e o índice (0-based) indica qual segmento contém a versão.

> **Recomendação:** escolha **uma única estratégia** por aplicação e mantenha-a em toda a API. Misturar estratégias diferentes gera inconsistência e dificulta o consumo por parte dos clientes.

### Versão como obrigatória ou opcional

Por padrão, quando o versionamento está habilitado, a versão é **obrigatória**. O comportamento depende da configuração:

- **Versão ausente** (e sem default configurado) → `MissingApiVersionException`, resultando em `400 Bad Request`.
- **Versão informada, mas não suportada** → `InvalidApiVersionException`, também `400 Bad Request`.

Há duas formas de relaxar a obrigatoriedade:

- **Definir uma versão default** com `setDefaultVersion("1.0")`: requisições sem versão passam a usar o default em vez de retornar 400.
- **Tornar opcional** com `setVersionRequired(false)`: sem um default configurado, a ausência de versão faz o framework usar a versão **mais recente** suportada.

> No repositório que acompanha este artigo combinamos as duas coisas — `setDefaultVersion("1.0")` e `setVersionRequired(false)` —, então uma chamada sem o header `X-API-Version` retorna a v1 (o default).

### Baseline versions e deprecação

Um recurso interessante é o suporte a **versões baseline**: você pode mapear um handler para `version = "1.1+"`, indicando "desta versão em diante". Isso permite evolução incremental sem multiplicar handlers a cada release. O framework também consegue enviar dicas de deprecação aos clientes via headers de resposta, facilitando migrações graduais.

---

## Boot 3 vs Boot 4: comparativo direto

| Aspecto | Spring Boot 3 | Spring Boot 4 |
|---|---|---|
| Suporte nativo | ❌ Não | ✅ Sim |
| Como se declara a versão | Anotação/condition customizada | Atributo `version` no `@RequestMapping` |
| Estratégias prontas | Manual | Header, Path, Query Param, Media Type |
| Boilerplate necessário | Alto | Mínimo |
| Configuração | Via código customizado | `ApiVersionConfigurer` ou properties |
| Versões baseline (`1.1+`) | Manual | Nativo |
| Dicas de deprecação | Manual | Nativo |
| Manutenção | Difícil em escala | Simples |

---

## Boas práticas ao versionar APIs

Independente da tecnologia, alguns princípios ajudam a manter o versionamento sustentável:

**Escolha uma única estratégia por aplicação.** O Spring suporta as quatro, mas misturá-las gera inconsistência. Path segment costuma ser a melhor escolha para APIs públicas (mais RESTful e cacheável); headers são ótimos para APIs internas entre microsserviços, mantendo as URLs limpas.

**Versione apenas quando houver breaking change.** Adicionar campos opcionais ou novos endpoints não justifica uma nova versão. Só versione quando a mudança quebra contratos existentes.

**Defina uma política de deprecação clara.** Aproveite as dicas de deprecação nativas e avise os clientes com antecedência antes de remover uma versão.

**Use versionamento semântico claro.** Números como `1.0` e `2.0` comunicam a magnitude das mudanças melhor do que esquemas arbitrários.

**Evite versionar demais.** Quanto mais versões ativas, mais custo de manutenção. Tente manter no máximo duas versões em paralelo e dê tempo para os clientes migrarem.

---

## Conclusão

O versionamento de API é uma prática essencial para qualquer API que precisa evoluir sem quebrar quem já a consome. Durante anos, o ecossistema Spring deixou essa responsabilidade para o desenvolvedor, resultando em soluções inconsistentes e cheias de boilerplate.

O Spring Boot 4, com o Spring Framework 7, muda esse cenário ao trazer suporte nativo: o atributo `version` direto nas anotações de mapeamento, configuração centralizada via `ApiVersionConfigurer` ou properties, e recursos avançados como versões baseline e dicas de deprecação. O resultado é um código mais limpo, padronizado e muito mais fácil de manter.

Se você ainda está no Spring Boot 3, esse é mais um bom motivo para planejar a migração.

---

*Gostou do artigo? Deixa um comentário com dúvidas ou compartilha sua experiência com versionamento de APIs no seu dia a dia.*
