package com.pokemon_advanced_service.infrastructure.adapter.pokeapi.processor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pokemon_advanced_service.domain.model.PokemonStats;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

@Component("pokemonStatsProcessor")
public class PokemonStatsProcessor implements Processor {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void process(Exchange exchange) throws Exception {
        String body = exchange.getMessage().getBody(String.class);
        JsonNode root = mapper.readTree(body);

        int hp = findStat(root, "hp");
        int attack = findStat(root, "attack");
        int defense = findStat(root, "defense");
        int specialAttack = findStat(root, "special-attack");
        int specialDefense = findStat(root, "special-defense");
        int speed = findStat(root, "speed");

        PokemonStats stats = new PokemonStats(
                hp, attack, defense, specialAttack, specialDefense, speed
        );

        exchange.getMessage().setBody(stats);
    }

    private int findStat(JsonNode root, String statName) {
        for (JsonNode stat : root.path("stats")) {
            if (stat.path("stat").path("name").asText().equals(statName)) {
                return stat.path("base_stat").asInt();
            }
        }
        return 0;
    }
}
