package org.example.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração do API Versioning.
 *
 * Aqui escolhemos resolver a versão a partir do header "X-API-Version".
 * O Spring também suporta versionar por query param, segmento de path ou
 * media type — basta trocar a estratégia abaixo.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer
                .useRequestHeader("X-API-Version")   // de onde a versão é lida
                .addSupportedVersions("1.0", "2.0")  // versões válidas
                .setDefaultVersion("1.0")            // usada quando o header não vem
                .setVersionRequired(false);          // não obriga o cliente a mandar versão
    }
}
