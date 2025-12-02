// src/main/java/com/pokemon_advanced_service/domain/ports/PokemonRepository.java
package com.pokemon_advanced_service.domain.ports;

import com.pokemon_advanced_service.domain.model.PokemonBasicInfo;
import com.pokemon_advanced_service.domain.model.PokemonStats;

import java.util.List;

public interface PokemonRepository {

    List<String> findPokemonNamesByType(String type);
    PokemonBasicInfo getBasicInfo(String name);
    PokemonStats getStats(String name);

}
