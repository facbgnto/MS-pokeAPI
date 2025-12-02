package com.pokemon_advanced_service.infrastructure.adapter.pokeapi;

import com.pokemon_advanced_service.domain.model.PokemonBasicInfo;
import com.pokemon_advanced_service.domain.model.PokemonStats;
import com.pokemon_advanced_service.domain.ports.PokemonRepository;
import org.apache.camel.ProducerTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PokemonRepositoryCamelAdapter implements PokemonRepository {

    private final ProducerTemplate producerTemplate;

    public PokemonRepositoryCamelAdapter(ProducerTemplate producerTemplate) {
        this.producerTemplate = producerTemplate;
    }

    @Override
    public List<String> findPokemonNamesByType(String type) {
        return producerTemplate.requestBodyAndHeader(
                "direct:getByType",
                null,
                "type", type,
                List.class
        );
    }

    @Override
    public PokemonBasicInfo getBasicInfo(String name) {
        return producerTemplate.requestBodyAndHeader(
                "direct:getPokemonBasic",
                null,
                "name", name,
                PokemonBasicInfo.class
        );
    }

    @Override
    public PokemonStats getStats(String name) {
        return producerTemplate.requestBodyAndHeader(
                "direct:getPokemonStats",
                null,
                "name", name,
                PokemonStats.class
        );
    }
}
