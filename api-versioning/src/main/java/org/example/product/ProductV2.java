package org.example.product;

import java.util.List;

/**
 * Representação v2 do produto: formato enriquecido, evolução da API.
 * Demonstra como a v2 pode adicionar campos sem quebrar quem ainda consome a v1.
 */
public record ProductV2(
        Long id,
        String name,
        double price,
        String currency,
        String category,
        List<String> specs) {
}
