package com.example.pokequest;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.pokequest.dataModel.PokeAPI;
import com.example.pokequest.dataModel.Pokedex;
import com.example.pokequest.dataModel.Pokemon;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {
    private final int MAX_ID = 900;
    Pokedex pokedex;
    Pokemon pokemon;
    int winID;
    ArrayList<Button> buttons = new ArrayList<>(4);
    ArrayList<ImageView> imageviews = new ArrayList<>(4);
    ArrayList<ProgressBar> progressbars = new ArrayList<>(4);


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        prepareViews();
        getPokedex();
    }

    private Retrofit getRetrofit() {
        return new Retrofit.Builder()
                .baseUrl("https://pokeapi.co/api/v2/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    private void getPokedex() {
        PokeAPI pokeAPI = getRetrofit().create(PokeAPI.class);
        Call<Pokedex> call = pokeAPI.getPokedex("pokemon/?limit=" + MAX_ID + "&offset=0");
        call.enqueue(new Callback<Pokedex>() {
            @Override
            public void onResponse(Call<Pokedex> call, Response<Pokedex> response) {
                pokedex = response.body();
                if (pokedex != null) {
                    // Toast.makeText(MainActivity.this, "Todo ha salido bien", Toast.LENGTH_LONG).show();
                    preparePokemon();
                } else {
                    Toast.makeText(MainActivity.this, "Algo ha salido mal", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Pokedex> call, Throwable t) {
                Toast.makeText(MainActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void getPokemonDetail(int id) {
        PokeAPI pokeAPI = getRetrofit().create(PokeAPI.class);
        Call<Pokemon> call = pokeAPI.getPokemon("pokemon/" + id);
        call.enqueue(new Callback<Pokemon>() {
            @Override
            public void onResponse(Call<Pokemon> call, Response<Pokemon> response) {
                pokemon = response.body();
                if (pokemon != null) {
                   // Toast.makeText(MainActivity.this, "Todo ha salido bien", Toast.LENGTH_LONG).show();
                    drawPokemon();
                } else {
                    Toast.makeText(MainActivity.this, "Algo ha salido mal", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Pokemon> call, Throwable t) {
                Toast.makeText(MainActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void prepareViews() {
        buttons.add(findViewById(R.id.button1));
        buttons.add(findViewById(R.id.button2));
        buttons.add(findViewById(R.id.button3));
        buttons.add(findViewById(R.id.button4));

        imageviews.add(findViewById(R.id.image1));
        imageviews.add(findViewById(R.id.image2));
        imageviews.add(findViewById(R.id.image3));
        imageviews.add(findViewById(R.id.image4));

        progressbars.add(findViewById(R.id.progressBar1));
        progressbars.add(findViewById(R.id.progressBar2));
        progressbars.add(findViewById(R.id.progressBar3));
        progressbars.add(findViewById(R.id.progressBar4));
    }

    private void resetViews() {
        for(ImageView imageView : imageviews ) {
            imageView.setImageDrawable(null);
        }

        for(ProgressBar progressBar : progressbars) {
            progressBar.setVisibility(ImageView.VISIBLE);
        }

        for(Button button : buttons) {
            button.setText(null);
        }
    }

    private void preparePokemon() {
        resetViews();
        getPokemonDetail(getRandomID());
    }

    private void drawPokemon() {
        Log.d("result", "printing pokemon with name " + pokemon.name);
        Picasso.get().load(pokemon.sprites.frontDefault).into(imageviews.get(0));
        Picasso.get().load(pokemon.sprites.backDefault).into(imageviews.get(1));
        Picasso.get().load(pokemon.sprites.frontShiny).into(imageviews.get(2));
        Picasso.get().load(pokemon.sprites.backShiny).into(imageviews.get(3));

        for(ProgressBar progressBar : progressbars) {
            progressBar.setVisibility(ImageView.INVISIBLE);
        }

        for(Button button : buttons) {
            int randomId = getRandomID();

            while (pokemon.id == randomId) {
                randomId = getRandomID();
            }

            button.setText(pokedex.results.get(randomId).name);
        }

        double random = Math.random();
        winID = (int)(random * 10);
        winID = winID % 4;

        buttons.get(winID).setText(pokemon.name);
    }

    private int getRandomID() {
        double random = Math.random();
        int randomID = (int)(random * 1000);
        randomID = randomID % 900;

        return randomID;
    }

}