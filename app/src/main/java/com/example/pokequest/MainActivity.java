package com.example.pokequest;

import android.content.DialogInterface;
import android.graphics.Color;
import android.nfc.Tag;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.pokequest.dataModel.PokeAPI;
import com.example.pokequest.dataModel.PokeButton;
import com.example.pokequest.dataModel.Pokedex;
import com.example.pokequest.dataModel.Pokemon;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    private final int MAX_ID = 900;
    Pokedex pokedex;
    Pokemon pokemon;
    int actualBgndIndex = 0;
    ArrayList<PokeButton> buttons = new ArrayList<>(4);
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

        for( Button button : buttons ) {
            button.setOnClickListener(this);
        }
    }

    private void resetViews() {
        for( ImageView imageView : imageviews ) {
            imageView.setImageDrawable(null);
        }

        for( ProgressBar progressBar : progressbars ) {
            progressBar.setVisibility(ImageView.VISIBLE);
        }

        for( Button button : buttons ) {
            button.setText(null);
            button.setTextColor(getResources().getColor(R.color.black, null));
            button.setBackground(getResources().getDrawable(R.drawable.capsule_button, null));
            button.setTypeface(ResourcesCompat.getFont(this, R.font.pokemon_hollow));
        }
        changeWallpaper();
    }

    private void preparePokemon() {
        resetViews();
        getPokemonDetail(getRandomID(900));
    }

    private void changeWallpaper() {
        int[] wallpapers = {
                R.drawable.wall1,
                R.drawable.wall2,
                R.drawable.wall3,
                R.drawable.wall4,
                R.drawable.wall5,
                R.drawable.wall6
        };
        int wIdx;

        do {
            wIdx = getRandomID(6);
        } while(actualBgndIndex == wIdx);

        int finalID = wallpapers[wIdx];
        LinearLayout mainLayout = findViewById(R.id.main);
        mainLayout.setBackground(getResources().getDrawable(finalID,null));
        actualBgndIndex = wIdx;
    }

    private void drawPokemon() {
        Log.d("result", "printing pokemon with name " + pokemon.name);
        Picasso.get().load(pokemon.sprites.frontDefault).into(imageviews.get(0));
        Picasso.get().load(pokemon.sprites.backDefault).into(imageviews.get(1));
        Picasso.get().load(pokemon.sprites.frontShiny).into(imageviews.get(2));
        Picasso.get().load(pokemon.sprites.backShiny).into(imageviews.get(3));

        for (ProgressBar progressBar : progressbars) {
            progressBar.setVisibility(ImageView.INVISIBLE);
        }

        for (PokeButton button : buttons) {
            int randomIdx = getRandomID(900);

            while (pokemon.id == randomIdx) {
                randomIdx = getRandomID(900);
            }

            button.setText(pokedex.results.get(randomIdx).name);
            button.pokemonID = randomIdx + 1;
        }

        double random = Math.random();
        int winIdx = (int) (random * 10);
        winIdx = winIdx % 4;

        buttons.get(winIdx).setText(pokemon.name);
        buttons.get(winIdx).pokemonID = pokemon.id;
    }

    private int getRandomID(int elements) {
        double random = Math.random();
        int randomID = (int)(random * 1000);
        randomID = randomID % elements;

        return randomID;
    }

    @Override
    public void onClick(View v) {
        PokeButton tappedButton;

        if ( v.getTag().equals("button1") ) {
            tappedButton = buttons.get(0);
        }
        else if ( v.getTag().equals("button2") ) {
            tappedButton = buttons.get(1);
        }
        else if ( v.getTag().equals("button3") ) {
            tappedButton = buttons.get(2);
        }
        else if ( v.getTag().equals("button4") ) {
            tappedButton = buttons.get(3);
        }
        else { tappedButton = null; }

        if(tappedButton != null) {
            if (tappedButton.pokemonID == pokemon.id) {
                Log.d("win","Has acertado");
                showMessage(true);
                tappedButton.setBackground(getResources().getDrawable(R.drawable.capsule_button_green, null));
            }
            else {
                Log.d("win","Has fallado anacardo");
                showMessage(false);
                tappedButton.setBackground(getResources().getDrawable(R.drawable.capsule_button_red, null));
                for (PokeButton button : buttons) {
                    if (button.pokemonID == pokemon.id) {
                        button.setBackground(getResources().getDrawable(R.drawable.capsule_button_green, null));
                        break;
                    }
                }
            }
        }
    }

    private void showMessage(Boolean won) {
        String message = "";

        if(won) {
           message = "Great! You have guessed this Pokémon's name. Do you want to try again?";
        }
        else {
            message = "Oh, no. This Pokémon is " + pokemon.name + ". Do you want try again?";
        }

        AlertDialog alertDialog = new AlertDialog.Builder(MainActivity.this).create();
        alertDialog.setTitle("Poké Quest");
        alertDialog.setMessage(message);
        alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        preparePokemon();
                    }
                });
        alertDialog.show();
    }
}