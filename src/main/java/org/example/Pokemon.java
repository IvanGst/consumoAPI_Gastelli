package org.example;

import java.util.List;

public record Pokemon(int id, String name, List<Type> types) {

    @Override
    public String toString() {
        String tipiPokemon = types.get(0).type().name();
        if (types.size() > 1) {
            tipiPokemon += " e " + types.get(1).type().name();
        }

        return "ID: " + id + " | Nome: " + name + " | Tipi: " + tipiPokemon;
    }
}
