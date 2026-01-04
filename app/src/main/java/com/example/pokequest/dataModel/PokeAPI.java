package com.example.pokequest.dataModel;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Url;

public interface PokeAPI {
    @GET
    Call<Pokedex> getPokedex(@Url String url);

    @GET
    Call<Pokemon> getPokemon(@Url String detailURL);

}
