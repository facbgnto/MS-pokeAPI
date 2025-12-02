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
public class PokemonTypeFilterService {

    private static final List<String> ALLOWED_TYPES = List.of(
            "water", "fire", "ground", "flying", "electric", "grass"
    );

    private final PokemonRepository pokemonRepository;

    public PokemonTypeFilterService(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
    }

    public PokemonFilteredResponse getPokemonByType(String type) {
        String effectiveType = (type == null || type.isBlank()) ? "fire" : type.toLowerCase();

        if (!ALLOWED_TYPES.contains(effectiveType)) {
            throw new InvalidParameterException("Tipo inválido. Tipos permitidos: " + ALLOWED_TYPES);
        }

        List<String> names = pokemonRepository.findPokemonNamesByType(effectiveType);
        List<PokemonBasicInfo> result = new ArrayList<>();

        for (String name : names) {
            result.add(pokemonRepository.getBasicInfo(name));
        }

        return new PokemonFilteredResponse(result, result.size());
    }

    public PokemonBasicInfo getPokemonBasicInfo(String name) {
        return pokemonRepository.getBasicInfo(name);
    }

    public PokemonStats getPokemonStats(String name) {
        return pokemonRepository.getStats(name);
    }
}
