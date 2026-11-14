package com.example.localkits;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Map;

public class Kitslista extends AppCompatActivity {

    private ArrayList<Lugar> lugares = new ArrayList<>();
    private LugarAdapter adapter;
    private ListView lvwLugares;
    private TextView txtTituloLista, txtVacio;
    private Button btnRegresar, btnAgregarLugar, btnActivarUbicacion;
    private String categoria, titulo;

    private DatabaseHelper db;
    private LocationManager locationManager;
    private Location ultimaUbicacion = null;
    private boolean permisoPreguntado = false;
    private ActivityResultLauncher<String[]> permisosLauncher;
    private ActivityResultLauncher<Intent> agregarLugarLauncher;

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            ultimaUbicacion = location;
            actualizaDistancias(location);
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
            actualizaBanner();
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            actualizaBanner();
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }
    };

    private boolean tienePermisoUbicacion() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean ubicacionActivada() {
        LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private void actualizaBanner() {
        if (!tienePermisoUbicacion()) {
            btnActivarUbicacion.setText(R.string.ubicacion_btn_permiso);
            btnActivarUbicacion.setVisibility(View.VISIBLE);
        } else if (!ubicacionActivada()) {
            btnActivarUbicacion.setText(R.string.ubicacion_btn_activar);
            btnActivarUbicacion.setVisibility(View.VISIBLE);
        } else {
            btnActivarUbicacion.setVisibility(View.GONE);
        }
    }

    private void abreAjustesApp() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.ajustes_error, Toast.LENGTH_LONG).show();
        }
    }

    private void abreAjustesUbicacion() {
        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.ajustes_error, Toast.LENGTH_LONG).show();
        }
    }

    private void pideUbicacion() {
        if (!tienePermisoUbicacion()) {
            boolean bloqueado = permisoPreguntado
                    && !ActivityCompat.shouldShowRequestPermissionRationale(
                    this, Manifest.permission.ACCESS_FINE_LOCATION);
            if (bloqueado) {
                abreAjustesApp();
            } else {
                permisosLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        } else if (!ubicacionActivada()) {
            abreAjustesUbicacion();
        }
    }

    private void actualizaDistancias(Location ubicacionUsuario) {
        float[] resultado = new float[1];
        for (Lugar lugar : lugares) {
            Location.distanceBetween(
                    ubicacionUsuario.getLatitude(), ubicacionUsuario.getLongitude(),
                    lugar.getLatitud(), lugar.getLongitud(), resultado);
            lugar.setDistanciaMetros(resultado[0]);
        }
        adapter.notifyDataSetChanged();
    }

    private void recargaLista() {
        lugares.clear();
        lugares.addAll(db.getLugaresPorCategoria(categoria));
        if (ultimaUbicacion != null) {
            actualizaDistancias(ultimaUbicacion);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    @SuppressLint("MissingPermission")
    private void iniciaUbicacion() {
        actualizaBanner();

        if (!tienePermisoUbicacion()) {
            return;
        }

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        locationManager.removeUpdates(locationListener);

        boolean gps = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean red = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        if (!gps && !red) {
            return;
        }

        Location ultima = null;

        if (gps) {
            try {
                ultima = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 10, locationListener);
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }

        if (red) {
            try {
                if (ultima == null) {
                    ultima = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                }
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 5000, 10, locationListener);
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }

        if (ultima != null) {
            ultimaUbicacion = ultima;
            actualizaDistancias(ultima);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kitslista);

        categoria = getIntent().getStringExtra("categoria");
        titulo = getIntent().getStringExtra("titulo");
        if (categoria == null) {
            categoria = "otros";
        }
        if (titulo == null) {
            titulo = getString(R.string.app_name);
        }

        txtTituloLista = findViewById(R.id.txtTituloLista);
        txtVacio = findViewById(R.id.txtVacio);
        btnRegresar = findViewById(R.id.btnRegresar);
        lvwLugares = findViewById(R.id.lvwLugares);
        btnAgregarLugar = findViewById(R.id.btnAgregarLugar);
        btnActivarUbicacion = findViewById(R.id.btnActivarUbicacion);

        txtTituloLista.setText(titulo);

        db = new DatabaseHelper(this);
        lugares.addAll(db.getLugaresPorCategoria(categoria));
        adapter = new LugarAdapter(this, lugares);
        lvwLugares.setAdapter(adapter);
        lvwLugares.setEmptyView(txtVacio);

        btnRegresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnActivarUbicacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pideUbicacion();
            }
        });

        agregarLugarLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult resultado) {
                        if (resultado.getResultCode() == RESULT_OK && resultado.getData() != null) {
                            Intent datos = resultado.getData();
                            Lugar nuevo = new Lugar(
                                    0,
                                    datos.getStringExtra("nombre"),
                                    datos.getStringExtra("descripcion"),
                                    datos.getStringExtra("horario"),
                                    categoria,
                                    datos.getDoubleExtra("latitud", 0),
                                    datos.getDoubleExtra("longitud", 0)
                            );
                            db.insertarLugar(nuevo);
                            recargaLista();
                            Toast.makeText(Kitslista.this, R.string.lugar_guardado,
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        btnAgregarLugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Kitslista.this, Kitsagregar.class);
                agregarLugarLauncher.launch(intent);
            }
        });

        permisosLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                new ActivityResultCallback<Map<String, Boolean>>() {
                    @Override
                    public void onActivityResult(Map<String, Boolean> resultado) {
                        permisoPreguntado = true;
                        iniciaUbicacion();
                    }
                }
        );

        if (!tienePermisoUbicacion()) {
            permisosLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        iniciaUbicacion();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}