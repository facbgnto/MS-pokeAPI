package com.pokemon_advanced_service.application.service;

import com.pokemon_advanced_service.domain.model.PokemonBasicInfo;
import com.pokemon_advanced_service.domain.model.PokemonFilteredResponse;
import com.pokemon_advanced_service.domain.model.PokemonStats;
import com.pokemon_advanced_service.domain.ports.PokemonRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PokemonDefenseFilterServiceTest {

    @Test
    void filterByDefense_ok() {
        // Mock del repositorio
        PokemonRepository repo = mock(PokemonRepository.class);

        // Nombres por tipo "fire"
        when(repo.findPokemonNamesByType("fire"))
                .thenReturn(List.of("pikachu", "charizard"));

        // Stats de cada uno
        when(repo.getStats("pikachu"))
                .thenReturn(new PokemonStats(35, 55, 40, 50, 50, 90)); // defensa 40

        when(repo.getStats("charizard"))
                .thenReturn(new PokemonStats(78, 84, 78, 109, 85, 100)); // defensa 78

        // Info básica de cada uno
        when(repo.getBasicInfo("pikachu"))
                .thenReturn(new PokemonBasicInfo("pikachu", 60, 112));

        when(repo.getBasicInfo("charizard"))
                .thenReturn(new PokemonBasicInfo("charizard", 90, 240));

        // Service bajo prueba
        PokemonDefenseFilterService service = new PokemonDefenseFilterService(repo);

        // Ejecutar: defensa mínima 70 → debería quedar solo charizard
        PokemonFilteredResponse response = service.filterByDefense("fire", 70);

        assertNotNull(response);
        assertEquals(1, response.getTotal());
        assertEquals(1, response.getResults().size());
        assertEquals("charizard", response.getResults().get(0).getName());

        // Verificamos que se usaron los métodos correctos
        verify(repo).findPokemonNamesByType("fire");
        verify(repo).getStats("pikachu");
        verify(repo).getStats("charizard");
        verify(repo).getBasicInfo("charizard");
        verify(repo, never()).getBasicInfo("pikachu"); // nunca se agrega porque no cumple defensa
    }
}
