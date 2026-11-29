/* Proyecto: LocalKits
 * Integrantes: David de la Vega Alonso & Enrique Joel Martínez Ruvalcaba
 * Carrera :Ingeniería en Computación y Sistemas
 * */

package com.example.localkits;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class LugarAdapter extends ArrayAdapter<Lugar> {

    public interface OnLugarAccionListener {
        void onEditar(Lugar lugar);

        void onEliminar(Lugar lugar);
    }

    private final OnLugarAccionListener listener;

    public LugarAdapter(Context context, ArrayList<Lugar> lugares, OnLugarAccionListener listener) {
        super(context, 0, lugares);
        this.listener = listener;
    }

    private int nombreCategoria(String categoria) {
        switch (categoria) {
            case "corrida":
                return R.string.menu_set_meals;
            case "rapida":
                return R.string.menu_fast_food;
            case "extranjera":
                return R.string.menu_international;
            case "cafes":
                return R.string.menu_cafes;
            case "ventas":
                return R.string.menu_ventas;
            default:
                return R.string.menu_other;
        }
    }

    private void abreMaps(Lugar lugar) {
        Uri uri = Uri.parse("https://www.google.com/maps/search/?api=1&query="
                + lugar.getLatitud() + "," + lugar.getLongitud());

        Intent intentMaps = new Intent(Intent.ACTION_VIEW, uri);
        intentMaps.setPackage("com.google.android.apps.maps");

        try {
            getContext().startActivity(intentMaps);
        } catch (ActivityNotFoundException e) {
            Intent intentNavegador = new Intent(Intent.ACTION_VIEW, uri);
            try {
                getContext().startActivity(intentNavegador);
            } catch (ActivityNotFoundException e2) {
                Toast.makeText(getContext(), R.string.maps_error, Toast.LENGTH_LONG).show();
            }
        }
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_lugar, parent, false);
        }

        final Lugar lugar = getItem(position);

        TextView txtCategoria = convertView.findViewById(R.id.txtItemCategoria);
        TextView txtNombre = convertView.findViewById(R.id.txtItemNombre);
        TextView txtDescripcion = convertView.findViewById(R.id.txtItemDescripcion);
        TextView txtHorario = convertView.findViewById(R.id.txtItemHorario);
        TextView txtDistancia = convertView.findViewById(R.id.txtItemDistancia);
        Button btnMaps = convertView.findViewById(R.id.btnItemMaps);
        Button btnEditar = convertView.findViewById(R.id.btnItemEditar);
        Button btnEliminar = convertView.findViewById(R.id.btnItemEliminar);

        if (lugar != null) {
            txtCategoria.setText(nombreCategoria(lugar.getCategoria()));
            txtNombre.setText(lugar.getNombre());
            txtDescripcion.setText(lugar.getDescripcion());
            txtHorario.setText(getContext().getString(R.string.item_horario, lugar.getHorario()));

            float distancia = lugar.getDistanciaMetros();
            if (distancia < 0) {
                txtDistancia.setText(R.string.item_distancia_desconocida);
            } else if (distancia < 1000) {
                txtDistancia.setText(getContext().getString(R.string.item_distancia_m, Math.round(distancia)));
            } else {
                txtDistancia.setText(getContext().getString(R.string.item_distancia_km, distancia / 1000f));
            }

            btnMaps.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    abreMaps(lugar);
                }
            });

            btnEditar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onEditar(lugar);
                    }
                }
            });

            btnEliminar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onEliminar(lugar);
                    }
                }
            });
        }

        return convertView;
    }
}