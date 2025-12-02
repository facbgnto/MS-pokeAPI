package com.pokemonAPI.infrastructure.config;

import com.pokemonAPI.domain.exception.PokeApiException;
import com.pokemonAPI.domain.exception.ResourceNotFoundException;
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
    public void configure() throws Exception {


        // MANEJO CENTRALIZADO DE ERRORES DE POKEAPI
        onException(HttpOperationFailedException.class)
                .log(LoggingLevel.ERROR,
                        "Error HTTP al invocar PokeAPI: status=${exception.statusCode}, body=${exception.responseBody}")
                .process(exchange -> {

                    HttpOperationFailedException e =
                            exchange.getProperty(Exchange.EXCEPTION_CAUGHT, HttpOperationFailedException.class);

                    int status = e.getStatusCode();
                    String uri = e.getUri(); // para dar más contexto en el mensaje

                    switch (status) {


                        // 400 - BAD REQUEST (Parámetros inválidos)
                        case 400:
                            exchange.setException(
                                    new PokeApiException(
                                            "400 - Parámetros inválidos enviados a PokeAPI (" + uri + ")",
                                            e
                                    )
                            );
                            break;


                        // 404 - NOT FOUND (Pokémon o recurso no existe)
                        case 404:
                            exchange.setException(
                                    new ResourceNotFoundException(
                                            "404 - Recurso no encontrado en PokeAPI (" + uri + ")"
                                    )
                            );
                            break;


                        // 503 - SERVICE UNAVAILABLE (API caída)
                        case 503:
                            exchange.setException(
                                    new PokeApiException(
                                            "503 - PokeAPI no disponible (" + uri + ")",
                                            e
                                    )
                            );
                            break;


                        // 500 - INTERNAL SERVER ERROR (PokeAPI falló)

                        case 500:
                            exchange.setException(
                                    new PokeApiException(
                                            "500 - Error interno en PokeAPI (" + uri + ")",
                                            e
                                    )
                            );
                            break;


                        // DEFAULT - Cualquier otro error
                        default:
                            exchange.setException(
                                    new PokeApiException(
                                            status + " - Error inesperado al consumir PokeAPI (" + uri + ")",
                                            e
                                    )
                            );
                    }
                })
                .handled(false);




        // 1) OBTENER LISTA DE POKÉMON POR TIPO
        from("direct:getPokemonByType")
                .routeId("route-getPokemonByType")
                .log("Consultando PokeAPI por tipo: ${header.type}")
                .toD(baseUrl + "type/${header.type}")
                .process("pokemonListProcessor");

        // 2) INFO BÁSICA POR NOMBRE
        from("direct:getPokemonBasic")
                .routeId("route-getPokemonBasic")
                .log("Consultando info básica para: ${header.name}")
                .toD(baseUrl + "pokemon/${header.name}")
                .process("pokemonBasicProcessor");


        // 3) STATS POR NOMBRE
        from("direct:getPokemonStats")
                .routeId("route-getPokemonStats")
                .log("Consultando stats para: ${header.name}")
                .toD(baseUrl + "pokemon/${header.name}")
                .process("pokemonStatsProcessor");
    }
}
