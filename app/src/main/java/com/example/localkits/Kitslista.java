/* Proyecto: LocalKits
 * Integrantes: David de la Vega Alonso & Enrique Joel Martínez Ruvalcaba
 * Carrera :Ingeniería en Computación y Sistemas
 * */
package com.example.localkits;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.location.LocationManagerCompat;
import androidx.core.util.Consumer;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Map;

public class Kitslista extends AppCompatActivity implements LocationListener {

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

    private void editaLugar(Lugar lugar) {
        Intent intent = new Intent(Kitslista.this, Kitsagregar.class);
        intent.putExtra("id", lugar.getId());
        intent.putExtra("nombre", lugar.getNombre());
        intent.putExtra("descripcion", lugar.getDescripcion());
        intent.putExtra("horario", lugar.getHorario());
        intent.putExtra("latitud", lugar.getLatitud());
        intent.putExtra("longitud", lugar.getLongitud());
        agregarLugarLauncher.launch(intent);
    }

    private void confirmaEliminar(final Lugar lugar) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.eliminar_titulo)
                .setMessage(getString(R.string.eliminar_mensaje, lugar.getNombre()))
                .setPositiveButton(R.string.eliminar_confirmar, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.eliminarLugar(lugar.getId());
                        recargaLista();
                        Toast.makeText(Kitslista.this, R.string.lugar_eliminado,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.eliminar_cancelar, null)
                .show();
    }

    @SuppressLint("MissingPermission")
    private void iniciaUbicacion() {
        actualizaBanner();

        if (!tienePermisoUbicacion()) {
            return;
        }

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        ArrayList<String> proveedoresActivos = new ArrayList<>();
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            proveedoresActivos.add(LocationManager.GPS_PROVIDER);
        }
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            proveedoresActivos.add(LocationManager.NETWORK_PROVIDER);
        }
        if (proveedoresActivos.isEmpty()) {
            return;
        }

        for (String proveedor : proveedoresActivos) {
            try {
                LocationManagerCompat.getCurrentLocation(locationManager,
                        proveedor,
                        (CancellationSignal) null,
                        ContextCompat.getMainExecutor(this),
                        new Consumer<Location>() {
                            @Override
                            public void accept(Location location) {
                                if (location != null) {
                                    Kitslista.this.onLocationChanged(location);
                                }
                            }
                        });
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kitslista);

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
        adapter = new LugarAdapter(this, lugares, new LugarAdapter.OnLugarAccionListener() {
            @Override
            public void onEditar(Lugar lugar) {
                editaLugar(lugar);
            }

            @Override
            public void onEliminar(Lugar lugar) {
                confirmaEliminar(lugar);
            }
        });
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
                            long id = datos.getLongExtra("id", 0);
                            Lugar lugar = new Lugar(
                                    id,
                                    datos.getStringExtra("nombre"),
                                    datos.getStringExtra("descripcion"),
                                    datos.getStringExtra("horario"),
                                    categoria,
                                    datos.getDoubleExtra("latitud", 0),
                                    datos.getDoubleExtra("longitud", 0)
                            );

                            if (id == 0) {
                                db.insertarLugar(lugar);
                                Toast.makeText(Kitslista.this, R.string.lugar_guardado,
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                db.actualizarLugar(lugar);
                                Toast.makeText(Kitslista.this, R.string.lugar_actualizado,
                                        Toast.LENGTH_SHORT).show();
                            }
                            recargaLista();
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
    protected void onResume() {
        super.onResume();
        iniciaUbicacion();
    }

    @Override
    public void onPause() {
        super.onPause();
        try {
            if (locationManager != null) {
                locationManager.removeUpdates(this);
            }
        } catch (SecurityException ex) {
            ex.printStackTrace();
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