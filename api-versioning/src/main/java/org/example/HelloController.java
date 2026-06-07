package org.example;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String hello() {
        return """
                Spring Boot 4 - API Versioning (porta 8080).

                Experimente o mesmo endpoint com versoes diferentes:
                - GET /api/products/42   (sem header  -> versao default 1.0)
                - GET /api/products/42   (header X-API-Version: 1.0 -> resposta enxuta)
                - GET /api/products/42   (header X-API-Version: 2.0 -> resposta enriquecida)
                """;
    }
}
