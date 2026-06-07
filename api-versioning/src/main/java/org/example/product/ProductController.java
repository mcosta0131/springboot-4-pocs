package org.example.product;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * NOVIDADE 1 — API Versioning (Spring Framework 7 / Spring Boot 4).
 *
 * O MESMO path "/api/products/{id}" tem dois handlers. O Spring escolhe qual
 * invocar com base na versão resolvida da requisição (aqui, do header
 * "X-API-Version" — veja {@link org.example.config.WebConfig}).
 *
 * Antes do Spring 7 isso exigia URLs diferentes (/v1/.., /v2/..) ou lógica
 * manual. Agora é declarativo via o atributo {@code version} do @GetMapping.
 */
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
                id,
                "Notebook Pro",
                7999.90,
                "BRL",
                "Eletrônicos",
                List.of("16GB RAM", "512GB SSD", "Tela 14\""));
    }
}
