package com.pokemonAPI.infrastructure.rest;

import com.pokemonAPI.application.service.PokemonDefenseFilterService;
import com.pokemonAPI.application.service.PokemonExpFilterService;
import com.pokemonAPI.application.service.PokemonTypeFilterService;
import com.pokemonAPI.application.service.PokemonWeightFilterService;
import com.pokemonAPI.domain.model.PokemonBasicInfo;
import com.pokemonAPI.domain.model.PokemonFilteredResponse;
import com.pokemonAPI.domain.model.PokemonStats;
import com.pokemonAPI.domain.ports.PokemonRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/pokemon")
public class PokemonController {

    private final PokemonRepository pokemonRepository;
    private final PokemonDefenseFilterService defenseFilterService;
    private final PokemonWeightFilterService weightFilterService;
    private final PokemonTypeFilterService typeFilterService;
    private final PokemonExpFilterService expFilterService;

    public PokemonController(PokemonRepository pokemonRepository,
                             PokemonDefenseFilterService defenseFilterService,
                             PokemonWeightFilterService weightFilterService,
                             PokemonTypeFilterService typeFilterService,
                             PokemonExpFilterService expFilterService) {
        this.pokemonRepository = pokemonRepository;
        this.defenseFilterService = defenseFilterService;
        this.weightFilterService = weightFilterService;
        this.typeFilterService = typeFilterService;
        this.expFilterService = expFilterService;
    }

    // -------- BASIC INFO --------

    @Operation(summary = "Obtiene la información básica de un Pokémon")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Pokémon no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Error al invocar PokeAPI",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{name}/basic")
    public PokemonBasicInfo getPokemonBasic(@PathVariable String name) {
        return pokemonRepository.getBasicInfo(name);
    }

    // -------- STATS --------

    @Operation(summary = "Obtiene las estadísticas de un Pokémon")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Pokémon no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{name}/stats")
    public PokemonStats getPokemonStats(@PathVariable String name) {
        return pokemonRepository.getStats(name);
    }

    // -------- FILTRO POR DEFENSA --------
    // Usa el método real: filterByDefense(String type, int minDefense)

    @Operation(summary = "Lista Pokémon por tipo cuyo valor de defensa es mayor o igual a minDefense")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/filter/defense")
    public PokemonFilteredResponse filterByDefense(
            @RequestParam String type,
            @RequestParam int minDefense
    ) {
        return defenseFilterService.filterByDefense(type, minDefense);
    }

    // -------- FILTRO POR PESO --------
    // Usa: filterByWeight(String type, int minWeight, int maxWeight)

    @Operation(summary = "Lista Pokémon por tipo dentro de un rango de peso")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/filter/weight")
    public PokemonFilteredResponse filterByWeight(
            @RequestParam String type,
            @RequestParam int minWeight,
            @RequestParam int maxWeight
    ) {
        return weightFilterService.filterByWeight(type, minWeight, maxWeight);
    }

    // -------- FILTRO POR TIPO --------
    // Usa: getPokemonByType(String type)

    @Operation(summary = "Lista Pokémon por tipo con reglas de negocio")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/filter/type")
    public PokemonFilteredResponse filterByType(@RequestParam String type) {
        return typeFilterService.getPokemonByType(type);
    }

    // -------- FILTRO POR EXP --------
    // Usa: filterByBaseExp(String type, int minExp)

    @Operation(summary = "Lista Pokémon por tipo filtrando por experiencia base mínima")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/filter/exp")
    public PokemonFilteredResponse filterByTypeAndExp(
            @RequestParam String type,
            @RequestParam int minExp
    ) {
        return expFilterService.filterByBaseExp(type, minExp);
    }




}
