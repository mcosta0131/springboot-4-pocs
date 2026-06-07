package org.example.product;

/**
 * Representação v1 do produto: formato enxuto, original da API.
 */
public record Product(Long id, String name, double price) {
}
