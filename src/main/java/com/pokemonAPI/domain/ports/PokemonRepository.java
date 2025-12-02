// src/main/java/com/pokemon_advanced_service/domain/ports/PokemonRepository.java
package com.pokemonAPI.domain.ports;

import com.pokemonAPI.domain.model.PokemonBasicInfo;
import com.pokemonAPI.domain.model.PokemonStats;

import java.util.List;

public interface PokemonRepository {

    List<String> findPokemonNamesByType(String type);
    PokemonBasicInfo getBasicInfo(String name);
    PokemonStats getStats(String name);

}
