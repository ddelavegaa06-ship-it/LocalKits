package com.example.localkits;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class Kitsagregar extends AppCompatActivity {

    private EditText edtNombre, edtDescripcion, edtHorario, edtCoordenadas;
    private Button btnGuardarLugar, btnCancelarLugar, btnVolverAgregar;

    private double[] leeCoordenadas(String texto) {
        String[] partes = texto.split(",");
        if (partes.length != 2) {
            return null;
        }
        try {
            double lat = Double.parseDouble(partes[0].trim());
            double lng = Double.parseDouble(partes[1].trim());
            if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
                return null;
            }
            return new double[]{lat, lng};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kitsagregar);

        edtNombre = findViewById(R.id.edtNombre);
        edtDescripcion = findViewById(R.id.edtDescripcion);
        edtHorario = findViewById(R.id.edtHorario);
        edtCoordenadas = findViewById(R.id.edtCoordenadas);
        btnGuardarLugar = findViewById(R.id.btnGuardarLugar);
        btnCancelarLugar = findViewById(R.id.btnCancelarLugar);
        btnVolverAgregar = findViewById(R.id.btnVolverAgregar);

        btnVolverAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnCancelarLugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnGuardarLugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombre = edtNombre.getText().toString().trim();
                String descripcion = edtDescripcion.getText().toString().trim();
                String horario = edtHorario.getText().toString().trim();
                String textoCoordenadas = edtCoordenadas.getText().toString().trim();

                if (nombre.isEmpty()) {
                    edtNombre.setError(getString(R.string.error_nombre));
                    edtNombre.requestFocus();
                    return;
                }

                double[] coordenadas = leeCoordenadas(textoCoordenadas);
                if (coordenadas == null) {
                    edtCoordenadas.setError(getString(R.string.error_coordenadas));
                    edtCoordenadas.requestFocus();
                    return;
                }

                Intent datos = new Intent();
                datos.putExtra("nombre", nombre);
                datos.putExtra("descripcion", descripcion);
                datos.putExtra("horario", horario);
                datos.putExtra("latitud", coordenadas[0]);
                datos.putExtra("longitud", coordenadas[1]);

                setResult(RESULT_OK, datos);
                finish();
            }
        });
    }
}