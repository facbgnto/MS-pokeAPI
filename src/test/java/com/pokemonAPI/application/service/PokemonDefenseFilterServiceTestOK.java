package com.pokemonAPI.application.service;

import com.pokemonAPI.domain.model.PokemonBasicInfo;
import com.pokemonAPI.domain.model.PokemonFilteredResponse;
import com.pokemonAPI.domain.model.PokemonStats;
import com.pokemonAPI.domain.ports.PokemonRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PokemonDefenseFilterServiceTestOK {

    @Test
    void filtrarPorDefensa_minimaCorrecta() {

        // Mock del repositorio
        PokemonRepository repo = mock(PokemonRepository.class);

        // Pokemones tipo "water"
        when(repo.findPokemonNamesByType("water"))
                .thenReturn(List.of("squirtle", "blastoise"));

        // Stats
        when(repo.getStats("squirtle"))
                .thenReturn(new PokemonStats(44, 48, 65, 50, 64, 43));  // DEF = 65

        when(repo.getStats("blastoise"))
                .thenReturn(new PokemonStats(79, 83, 100, 85, 105, 78)); // DEF = 100

        // Info básica
        when(repo.getBasicInfo("squirtle"))
                .thenReturn(new PokemonBasicInfo("squirtle", 50, 63));

        when(repo.getBasicInfo("blastoise"))
                .thenReturn(new PokemonBasicInfo("blastoise", 90, 239));

        // Servicio a probar
        PokemonDefenseFilterService service = new PokemonDefenseFilterService(repo);

        // Filtrar defensa mínima 90 → solo Blastoise califica
        PokemonFilteredResponse response = service.filterByDefense("water", 90);

        // Verificaciones correctas
        assertNotNull(response);
        assertEquals(1, response.getTotal());
        assertEquals("blastoise", response.getResults().get(0).getName());

        verify(repo).findPokemonNamesByType("water");
        verify(repo).getStats("squirtle");
        verify(repo).getStats("blastoise");
        verify(repo).getBasicInfo("blastoise");
        verify(repo, never()).getBasicInfo("squirtle");
    }
}
