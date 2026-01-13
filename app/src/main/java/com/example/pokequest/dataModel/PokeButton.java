package com.example.pokequest.dataModel;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.Button;

public class PokeButton extends androidx.appcompat.widget.AppCompatButton {
    public int pokemonID;

    public PokeButton(Context context) {
        super(context);
    }

    public PokeButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public PokeButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }



}
