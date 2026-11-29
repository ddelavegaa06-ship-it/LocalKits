/* Proyecto: LocalKits
 * Integrantes: David de la Vega Alonso & Enrique Joel Martínez Ruvalcaba
 * Carrera :Ingeniería en Computación y Sistemas
 * */
package com.example.localkits;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Kitsplash extends AppCompatActivity {

    private ProgressBar pgbProgreso;

    private final Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            pgbProgreso.incrementProgressBy(msg.arg1);
        }
    };

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kitsplash);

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

        pgbProgreso = findViewById(R.id.pgbProgreso);
        pgbProgreso.setProgress(0);

        Thread timer = new Thread() {
            @Override
            public void run() {
                super.run();
                try {
                    for (int i = 0; i < 10; i++) {
                        sleep(300);

                        Message msg = handler.obtainMessage();
                        msg.arg1 = 10;
                        handler.sendMessage(msg);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } finally {
                    Intent abreVentanaPrincipal = new Intent(Kitsplash.this, Kitsmenu.class);
                    startActivity(abreVentanaPrincipal);
                    finish();
                }
            }
        };
        timer.start();
    }
}