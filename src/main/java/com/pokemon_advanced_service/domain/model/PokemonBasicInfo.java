package com.pokemon_advanced_service.domain.model;

public class PokemonBasicInfo {

    private String name;
    private int weight;
    private int baseExperience;

    public PokemonBasicInfo() {
    }

    public PokemonBasicInfo(String name, int weight, int baseExperience) {
        this.name = name;
        this.weight = weight;
        this.baseExperience = baseExperience;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getBaseExperience() {
        return baseExperience;
    }

    public void setBaseExperience(int baseExperience) {
        this.baseExperience = baseExperience;
    }
}
