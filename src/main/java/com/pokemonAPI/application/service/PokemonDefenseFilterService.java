package com.pokemonAPI.application.service;

import com.pokemonAPI.domain.exception.InvalidParameterException;
import com.pokemonAPI.domain.model.PokemonBasicInfo;
import com.pokemonAPI.domain.model.PokemonFilteredResponse;
import com.pokemonAPI.domain.model.PokemonStats;
import com.pokemonAPI.domain.ports.PokemonRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PokemonDefenseFilterService {

    private static final List<String> ALLOWED_TYPES = List.of(
            "water", "fire", "ground", "flying", "electric", "grass"
    );

    private final PokemonRepository pokemonRepository;

    public PokemonDefenseFilterService(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
    }

    public PokemonFilteredResponse filterByDefense(String type, int minDefense) {
        if (minDefense < 0) {
            throw new InvalidParameterException("El valor mínimo de defensa debe ser >= 0");
        }

        String effectiveType = (type == null || type.isBlank()) ? "fire" : type.toLowerCase();
        if (!ALLOWED_TYPES.contains(effectiveType)) {
            throw new InvalidParameterException("Tipo inválido. Tipos permitidos: " + ALLOWED_TYPES);
        }

        List<String> names = pokemonRepository.findPokemonNamesByType(effectiveType);

        List<PokemonBasicInfo> filtered = new ArrayList<>();
        for (String name : names) {
            PokemonStats stats = pokemonRepository.getStats(name);
            if (stats.getDefense() >= minDefense) {
                filtered.add(pokemonRepository.getBasicInfo(name));
            }
        }

        return new PokemonFilteredResponse(filtered, filtered.size());
    }
}
