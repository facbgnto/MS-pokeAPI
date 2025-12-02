package com.pokemon_advanced_service.domain.model;

import java.util.List;

public class PokemonFilteredResponse {

    private List<PokemonBasicInfo> results;
    private long total;

    public PokemonFilteredResponse() {
    }

    public PokemonFilteredResponse(List<PokemonBasicInfo> results, long total) {
        this.results = results;
        this.total = total;
    }

    public List<PokemonBasicInfo> getResults() {
        return results;
    }

    public void setResults(List<PokemonBasicInfo> results) {
        this.results = results;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}
