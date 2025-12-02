package com.pokemonAPI.application.service;

import com.pokemonAPI.domain.model.PokemonBasicInfo;
import com.pokemonAPI.domain.model.PokemonFilteredResponse;
import com.pokemonAPI.domain.model.PokemonStats;
import com.pokemonAPI.domain.ports.PokemonRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PokemonDefenseFilterServiceNombreInvalidoTest {

    @Test
    void debePasarCuandoElNombreRealEsPikachu() {
        PokemonRepository repo = mock(PokemonRepository.class);

        // Retorna solo "pikachu"
        when(repo.findPokemonNamesByType("electric"))
                .thenReturn(List.of("pikachu"));

        when(repo.getStats("pikachu"))
                .thenReturn(new PokemonStats(35, 55, 40, 50, 50, 90));

        when(repo.getBasicInfo("pikachu"))
                .thenReturn(new PokemonBasicInfo("pikachu", 60, 112));

        PokemonDefenseFilterService service = new PokemonDefenseFilterService(repo);

        PokemonFilteredResponse response = service.filterByDefense("electric", 30);

        assertNotNull(response);
        assertEquals(1, response.getTotal());
        assertEquals("pikachu", response.getResults().get(0).getName());
    }
}
