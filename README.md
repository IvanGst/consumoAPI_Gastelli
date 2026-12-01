# Ricerca Pokémon

Applicazione Java da console che cerca un Pokémon per nome o ID. Prima controlla
il database SQLite locale `pokemon.db`; solo se il Pokémon non è presente
contatta PokéAPI, salva ID, nome, tipo principale ed eventuale tipo secondario,
e mostra il risultato.

## Requisiti

- JDK 25
- Maven
- Connessione Internet per le ricerche non ancora presenti nella cache

## Avvio

Dalla cartella del progetto:

```shell
mvn compile exec:java
```

Inserire un nome (per esempio `pikachu`) o un ID (per esempio `25`). Digitare
`esci` per terminare. Il database viene creato automaticamente nella cartella
di avvio dell'applicazione.

Postman non è richiesto: l'applicazione effettua le richieste HTTPS direttamente
con `HttpClient`. Può essere usato facoltativamente per provare l'endpoint
`https://pokeapi.co/api/v2/pokemon/pikachu`.
