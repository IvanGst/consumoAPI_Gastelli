package org.example;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DATABASE_URL = "jdbc:sqlite:pokemon.db";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DATABASE_URL);
             Scanner scanner = new Scanner(System.in)) {

            creaTabella(conn);
            API api = new API();
            System.out.println("Scrivi il nome o l'ID di un Pokémon. Scrivi 'esci' per terminare.");

            while (true) {
                System.out.print("> ");
                String ricerca = scanner.nextLine().trim().toLowerCase();

                if (ricerca.equals("esci")) {
                    break;
                }

                if (ricerca.isEmpty()) {
                    System.out.println("Inserisci un nome o un ID.");
                    continue;
                }

                try {
                    Pokemon pokemon = cercaNelDatabase(conn, ricerca);

                    if (pokemon != null) {
                        System.out.println("Trovato nel database:");
                        System.out.println(pokemon);
                    } else {
                        pokemon = api.getPokemonByName(ricerca);
                        salvaNelDatabase(conn, pokemon);
                        System.out.println("Trovato su PokéAPI e salvato nel database:");
                        System.out.println(pokemon);
                    }
                } catch (IOException e) {
                    System.out.println("Errore nella richiesta a PokéAPI: " + e.getMessage());
                } catch (SQLException e) {
                    System.out.println("Errore nel database: " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("La richiesta è stata interrotta.");
                    break;
                }
            }
        } catch (SQLException e) {
            System.out.println("Impossibile aprire il database: " + e.getMessage());
        }
    }

    private static void creaTabella(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS pokemon ("
                + "id INTEGER PRIMARY KEY, "
                + "name TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + "type1 TEXT NOT NULL, "
                + "type2 TEXT)";

        try (Statement statement = conn.createStatement()) {
            statement.execute(sql);
        }
    }

    private static Pokemon cercaNelDatabase(Connection conn, String ricerca) throws SQLException {
        String sql = "SELECT id, name, type1, type2 FROM pokemon "
                + "WHERE lower(name) = ? OR CAST(id AS TEXT) = ?";

        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, ricerca);
            statement.setString(2, ricerca);

            try (ResultSet risultato = statement.executeQuery()) {
                if (risultato.next()) {
                    int id = risultato.getInt("id");
                    String nome = risultato.getString("name");
                    String tipo1 = risultato.getString("type1");
                    String tipo2 = risultato.getString("type2");
                    List<Type> tipi = new ArrayList<>();
                    tipi.add(new Type(new TypeInfo(tipo1)));
                    if (tipo2 != null) {
                        tipi.add(new Type(new TypeInfo(tipo2)));
                    }

                    return new Pokemon(id, nome, tipi);
                }
            }
        }

        return null;
    }

    private static void salvaNelDatabase(Connection conn, Pokemon pokemon) throws SQLException {
        List<Type> tipi = pokemon.types();
        String tipo1 = tipi.get(0).type().name();
        String tipo2 = null;

        if (tipi.size() > 1) {
            tipo2 = tipi.get(1).type().name();
        }

        String sql = "INSERT OR REPLACE INTO pokemon (id, name, type1, type2) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, pokemon.id());
            statement.setString(2, pokemon.name());
            statement.setString(3, tipo1);
            statement.setString(4, tipo2);
            statement.executeUpdate();
        }
    }
}
