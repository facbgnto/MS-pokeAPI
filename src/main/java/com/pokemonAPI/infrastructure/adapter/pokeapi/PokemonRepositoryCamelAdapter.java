package com.pokemonAPI.infrastructure.adapter.pokeapi;

import com.pokemonAPI.domain.exception.PokeApiException;
import com.pokemonAPI.domain.exception.ResourceNotFoundException;
import com.pokemonAPI.domain.model.PokemonBasicInfo;
import com.pokemonAPI.domain.model.PokemonStats;
import com.pokemonAPI.domain.ports.PokemonRepository;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.component.direct.DirectConsumerNotAvailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PokemonRepositoryCamelAdapter implements PokemonRepository {

    private static final Logger log = LoggerFactory.getLogger(PokemonRepositoryCamelAdapter.class);

    private final ProducerTemplate producerTemplate;

    public PokemonRepositoryCamelAdapter(ProducerTemplate producerTemplate) {
        this.producerTemplate = producerTemplate;
    }

    @Override
    public List<String> findPokemonNamesByType(String type) {
        log.info("Buscando pokémon por tipo: {}", type);
        return callCamelRoute(
                "direct:getPokemonByType",   // 👈 DEBE COINCIDIR CON CamelRoutesConfig
                "type",
                type,
                List.class
        );
    }

    @Override
    public PokemonBasicInfo getBasicInfo(String name) {
        log.info("Obteniendo información básica para: {}", name);
        return callCamelRoute(
                "direct:getPokemonBasic",
                "name",
                name,
                PokemonBasicInfo.class
        );
    }

    @Override
    public PokemonStats getStats(String name) {
        log.info("Obteniendo stats para: {}", name);
        return callCamelRoute(
                "direct:getPokemonStats",
                "name",
                name,
                PokemonStats.class
        );
    }

    /**
     * Helper genérico para invocar rutas Camel y des-envolver excepciones.
     */
    private <T> T callCamelRoute(String uri, String headerName, Object headerValue, Class<T> responseType) {
        try {
            return producerTemplate.requestBodyAndHeader(
                    uri,
                    null,
                    headerName,
                    headerValue,
                    responseType
            );
        } catch (CamelExecutionException e) {
            Throwable cause = e.getCause();

            // 404 que seteas en CamelRoutesConfig
            if (cause instanceof ResourceNotFoundException rnf) {
                log.warn("Recurso no encontrado desde Camel: {}", rnf.getMessage());
                throw rnf; // la maneja GlobalExceptionHandler -> 404
            }

            // Errores funcionales / técnicos de PokeAPI
            if (cause instanceof PokeApiException pae) {
                log.error("Error de PokeAPI desde Camel: {}", pae.getMessage(), pae);
                throw pae; // la maneja GlobalExceptionHandler -> POKEAPI_ERROR (500/503)
            }

            // Route Camel no registrada o mal nombrada
            if (cause instanceof DirectConsumerNotAvailableException dcna) {
                String msg = "Ruta Camel no disponible: " + uri;
                log.error(msg + " - {}", dcna.getMessage());
                throw new PokeApiException(msg, dcna); // terminará en handler de PokeApiException
            }

            // Cualquier otra cosa rara, se propaga como 500 genérico
            log.error("Error inesperado desde Camel al invocar {}: {}", uri, e.getMessage(), e);
            throw e;
        }
    }
}
