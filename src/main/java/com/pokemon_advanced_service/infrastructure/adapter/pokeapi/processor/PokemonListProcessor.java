package com.pokemon_advanced_service.infrastructure.adapter.pokeapi.processor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Component("pokemonListProcessor")
public class PokemonListProcessor implements Processor {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void process(Exchange exchange) throws Exception {
        String body = exchange.getMessage().getBody(String.class);
        JsonNode root = mapper.readTree(body);

        // PokeAPI type endpoint → "pokemon":[{"pokemon":{"name":"bulbasaur",...}}, ...]
        List<String> names = StreamSupport.stream(root.path("pokemon").spliterator(), false)
                .map(node -> node.path("pokemon").path("name").asText())
                .collect(Collectors.toList());

        exchange.getMessage().setBody(names);
    }
}
