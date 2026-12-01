package org.example;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class API {
    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseURL = "https://pokeapi.co/api/v2/";

    public Pokemon getPokemonByName(String name) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(baseURL + "pokemon/" + name))
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Pokémon non trovato o errore HTTP "
                    + response.statusCode());
        }

        Gson gson = new Gson();
        return gson.fromJson(response.body(), Pokemon.class);
    }
}
