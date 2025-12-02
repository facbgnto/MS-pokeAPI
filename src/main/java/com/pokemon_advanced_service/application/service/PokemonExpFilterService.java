package com.pokemon_advanced_service.application.service;

import com.pokemon_advanced_service.domain.exception.InvalidParameterException;
import com.pokemon_advanced_service.domain.model.PokemonBasicInfo;
import com.pokemon_advanced_service.domain.model.PokemonFilteredResponse;
import com.pokemon_advanced_service.domain.ports.PokemonRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PokemonExpFilterService {

    private static final List<String> ALLOWED_TYPES = List.of(
            "water", "fire", "ground", "flying", "electric", "grass"
    );

    private final PokemonRepository pokemonRepository;

    public PokemonExpFilterService(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
    }

    public PokemonFilteredResponse filterByBaseExp(String type, int minExp) {
        if (minExp < 0) {
            throw new InvalidParameterException("La experiencia base mínima debe ser >= 0");
        }

        String effectiveType = (type == null || type.isBlank()) ? "fire" : type.toLowerCase();
        if (!ALLOWED_TYPES.contains(effectiveType)) {
            throw new InvalidParameterException("Tipo inválido. Tipos permitidos: " + ALLOWED_TYPES);
        }

        List<String> names = pokemonRepository.findPokemonNamesByType(effectiveType);

        List<PokemonBasicInfo> filtered = new ArrayList<>();
        for (String name : names) {
            PokemonBasicInfo basic = pokemonRepository.getBasicInfo(name);
            int baseExp = basic.getBaseExperience();
            if (baseExp >= minExp) {
                filtered.add(basic);
            }
        }

        return new PokemonFilteredResponse(filtered, filtered.size());
    }
}
