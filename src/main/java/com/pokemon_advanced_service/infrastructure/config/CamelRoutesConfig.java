package com.pokemon_advanced_service.infrastructure.config;

import com.pokemon_advanced_service.domain.exception.PokeApiException;
import com.pokemon_advanced_service.domain.exception.ResourceNotFoundException;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.http.base.HttpOperationFailedException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CamelRoutesConfig extends RouteBuilder {

    @Value("${pokeapi.base-url}")
    private String baseUrl;

    @Override
    public void configure() {

        // ==========================
        // MANEJO DE ERRORES POKEAPI
        // ==========================
        onException(HttpOperationFailedException.class)
                .handled(true)
                .process(exchange -> {
                    HttpOperationFailedException cause =
                            exchange.getProperty(Exchange.EXCEPTION_CAUGHT, HttpOperationFailedException.class);

                    int statusCode = cause.getStatusCode();

                    if (statusCode == 404) {
                        throw new ResourceNotFoundException("Recurso no encontrado en PokeAPI");
                    } else {
                        throw new PokeApiException("Error al llamar a PokeAPI. Código: " + statusCode, cause);
                    }
                });

        onException(Exception.class)
                .handled(false)
                .log(LoggingLevel.ERROR, "Error inesperado en ruta Camel: ${exception.message}");

        // ==========================
        // RUTAS DINÁMICAS CAMEL
        // ==========================

        // 1) Obtener Pokemons por tipo
        from("direct:getByType")
                .routeId("route-getByType")
                .log("Consultando pokemons por tipo: ${header.type}")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader(Exchange.HTTP_URI, simple(baseUrl + "type/${header.type}"))
                .toD("${header.CamelHttpUri}")
                .process("pokemonListProcessor");

        // 2) Obtener info básica por nombre
        from("direct:getPokemonBasic")
                .routeId("route-getPokemonBasic")
                .log("Consultando info básica para: ${header.name}")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader(Exchange.HTTP_URI, simple(baseUrl + "pokemon/${header.name}"))
                .toD("${header.CamelHttpUri}")
                .process("pokemonBasicProcessor");

        // 3) Obtener stats por nombre
        from("direct:getPokemonStats")
                .routeId("route-getPokemonStats")
                .log("Consultando stats para: ${header.name}")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader(Exchange.HTTP_URI, simple(baseUrl + "pokemon/${header.name}"))
                .toD("${header.CamelHttpUri}")
                .process("pokemonStatsProcessor");
    }
}
