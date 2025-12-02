package com.pokemon_advanced_service.infrastructure.rest;

import com.pokemon_advanced_service.application.service.PokemonTypeFilterService;
import com.pokemon_advanced_service.application.service.PokemonDefenseFilterService;
import com.pokemon_advanced_service.application.service.PokemonWeightFilterService;
import com.pokemon_advanced_service.application.service.PokemonExpFilterService;

import com.pokemon_advanced_service.domain.model.PokemonBasicInfo;
import com.pokemon_advanced_service.domain.model.PokemonFilteredResponse;
import com.pokemon_advanced_service.domain.model.PokemonStats;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pokemon")
@Tag(name = "Pokemon API", description = "Microservicio con filtros avanzados usando PokeAPI + Camel")
public class PokemonController {

    private final PokemonTypeFilterService pokemonTypeFilterService;
    private final PokemonDefenseFilterService pokemonDefenseFilterService;
    private final PokemonWeightFilterService pokemonWeightFilterService;
    private final PokemonExpFilterService pokemonExpFilterService;

    public PokemonController(
            PokemonTypeFilterService pokemonTypeFilterService,
            PokemonDefenseFilterService pokemonDefenseFilterService,
            PokemonWeightFilterService pokemonWeightFilterService,
            PokemonExpFilterService pokemonExpFilterService
    ) {
        this.pokemonTypeFilterService = pokemonTypeFilterService;
        this.pokemonDefenseFilterService = pokemonDefenseFilterService;
        this.pokemonWeightFilterService = pokemonWeightFilterService;
        this.pokemonExpFilterService = pokemonExpFilterService;
    }

    // -------- EXISTENTES --------

    @Operation(summary = "Obtiene Pokémon filtrados por tipo elemental")
    @GetMapping("/type/{type}")
    public PokemonFilteredResponse getByType(
            @Parameter(description = "Tipo elemental: water, fire, ground, flying, electric, grass")
            @PathVariable String type) {
        return pokemonTypeFilterService.getPokemonByType(type);
    }

    @Operation(summary = "Obtiene información básica de un Pokémon por nombre")
    @GetMapping("/{name}/basic")
    public PokemonBasicInfo getBasic(@PathVariable String name) {
        return pokemonTypeFilterService.getPokemonBasicInfo(name);
    }

    @Operation(summary = "Obtiene estadísticas de un Pokémon por nombre")
    @GetMapping("/{name}/stats")
    public PokemonStats getStats(@PathVariable String name) {
        return pokemonTypeFilterService.getPokemonStats(name);
    }

    // -------- NUEVOS FILTROS --------

    @Operation(
            summary = "Filtra Pokémon por defensa mínima",
            description = "Ejemplo: /api/v1/pokemon/defense?min=80&type=fire"
    )
    @GetMapping("/defense")
    public PokemonFilteredResponse filterByDefense(
            @RequestParam int min,
            @RequestParam(required = false)
            @Parameter(description = "Tipo (opcional). Default: fire")
            String type
    ) {
        return pokemonDefenseFilterService.filterByDefense(type, min);
    }

    @Operation(
            summary = "Filtra Pokémon por rango de peso",
            description = "Ejemplo: /api/v1/pokemon/weight?min=10&max=300&type=water"
    )
    @GetMapping("/weight")
    public PokemonFilteredResponse filterByWeight(
            @RequestParam int min,
            @RequestParam int max,
            @RequestParam(required = false)
            @Parameter(description = "Tipo (opcional). Default: fire")
            String type
    ) {
        return pokemonWeightFilterService.filterByWeight(type, min, max);
    }

    @Operation(
            summary = "Filtra Pokémon por experiencia base mínima",
            description = "Ejemplo: /api/v1/pokemon/exp?min=100&type=grass"
    )
    @GetMapping("/exp")
    public PokemonFilteredResponse filterByExp(
            @RequestParam int min,
            @RequestParam(required = false)
            @Parameter(description = "Tipo (opcional). Default: fire")
            String type
    ) {
        return pokemonExpFilterService.filterByBaseExp(type, min);
    }
}
