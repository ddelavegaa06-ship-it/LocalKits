/* Proyecto: LocalKits
 * Integrantes: David de la Vega Alonso & Enrique Joel Martínez Ruvalcaba
 * Carrera :Ingeniería en Computación y Sistemas
 * */
package com.example.localkits;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Kitsmenu extends AppCompatActivity {

    private Button btnComidaCorrida, btnComidaRapida, btnExtranjera, btnCafes, btnVentas, btnOtros;

    private void abreLista(String categoria, int tituloRes) {
        Intent intent = new Intent(Kitsmenu.this, Kitslista.class);
        intent.putExtra("categoria", categoria);
        intent.putExtra("titulo", getString(tituloRes));
        startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kitsmenu);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content),
                new OnApplyWindowInsetsListener() {
                    @NonNull
                    @Override
                    public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                                                                  @NonNull WindowInsetsCompat insets) {
                        Insets barras = insets.getInsets(
                                WindowInsetsCompat.Type.systemBars()
                                        | WindowInsetsCompat.Type.displayCutout()
                                        | WindowInsetsCompat.Type.ime());
                        v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
                        return WindowInsetsCompat.CONSUMED;
                    }
                });

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnComidaCorrida = findViewById(R.id.btnComidaCorrida);
        btnComidaRapida = findViewById(R.id.btnComidaRapida);
        btnExtranjera = findViewById(R.id.btnExtranjera);
        btnCafes = findViewById(R.id.btnCafes);
        btnVentas = findViewById(R.id.btnVentas);
        btnOtros = findViewById(R.id.btnOtros);

        btnComidaCorrida.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abreLista("corrida", R.string.menu_set_meals);
            }
        });

        btnComidaRapida.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abreLista("rapida", R.string.menu_fast_food);
            }
        });

        btnExtranjera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abreLista("extranjera", R.string.menu_international);
            }
        });

        btnCafes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abreLista("cafes", R.string.menu_cafes);
            }
        });

        btnVentas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abreLista("ventas", R.string.menu_ventas);
            }
        });

        btnOtros.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abreLista("otros", R.string.menu_other);
            }
        });
    }
}