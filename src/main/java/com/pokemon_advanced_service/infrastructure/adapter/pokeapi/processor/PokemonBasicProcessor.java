package com.pokemon_advanced_service.infrastructure.adapter.pokeapi.processor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pokemon_advanced_service.domain.model.PokemonBasicInfo;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

@Component("pokemonBasicProcessor")
public class PokemonBasicProcessor implements Processor {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void process(Exchange exchange) throws Exception {
        String body = exchange.getMessage().getBody(String.class);
        JsonNode root = mapper.readTree(body);

        String name = root.path("name").asText();
        int weight = root.path("weight").asInt();
        int baseExp = root.path("base_experience").asInt();

        PokemonBasicInfo basic = new PokemonBasicInfo(name, weight, baseExp);

        exchange.getMessage().setBody(basic);
    }
}
