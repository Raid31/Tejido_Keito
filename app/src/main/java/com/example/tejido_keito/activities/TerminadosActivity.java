package com.example.tejido_keito.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tejido_keito.R;
import com.example.tejido_keito.adapters.TerminadoAdapter;
import com.example.tejido_keito.models.TejidoTerminado;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.example.tejido_keito.database.KeitoDbHelper;
import com.example.tejido_keito.models.Patron;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Muestra los tejidos que el usuario ya termino, guardados en Firebase Realtime Database
 * (usuarios/{uid}/terminados).
 * <p>
 *     La lista se actualiza sola con un ValueEventListener: si algo cambia en la nube,
 *     aparece en pantalla sin tener que recargar
 * </p>
 */
public class TerminadosActivity extends AppCompatActivity {

    private TerminadoAdapter adapter;
    private TextView tvVacio;
    private RecyclerView rvTerminados;
    private DatabaseReference referencia;
    private ValueEventListener listener;
    private KeitoDbHelper dbHelper;

    // Hilo secundario para las consultas a la base de datos
    private final ExecutorService ejecutor = Executors.newSingleThreadExecutor();

    /**
     * arma la lista y busca el nodo del usuario en Firebase
     *
     * @param savedInstanceState estado anterior de la pantalla, si lo hay (por ejemplo al girar el teléfono)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terminados);

        tvVacio = findViewById(R.id.tvVacioTerminados);
        rvTerminados = findViewById(R.id.rvTerminados);
        rvTerminados.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TerminadoAdapter(this::confirmarQuitar);
        rvTerminados.setAdapter(adapter);

        // Las imagenes de los patrones estan en SQLite: se leen en segundo plano
        dbHelper = new KeitoDbHelper(this);
        ejecutor.execute(() -> {
            List<Patron> patrones = dbHelper.obtenerPatrones();
            Map<Integer, Integer> imagenes = new HashMap<>();
            for (Patron p : patrones) {
                imagenes.put(p.getId(), p.getImagenResId());
            }
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                adapter.setImagenes(imagenes);
            });
        });

        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            Toast.makeText(this, "Inicia sesión para ver tus tejidos", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Cada usuario tiene su propio nodo, asi las reglas dejan leer solo lo suyo
        referencia = FirebaseDatabase.getInstance().getReference("usuarios")
                .child(usuario.getUid())
                .child("terminados");
    }

    /**
     * Empieza a escuchar los cambios de la nube cuando la pantalla se ve
     */
    @Override
    protected void onStart() {
        super.onStart();
        if (referencia == null) {
            return;
        }

        listener = new ValueEventListener() {
            /**
             * Se llama la primera vez y cada vez que cambian los datos en la nube.
             * Convierte cada nodo en un TejidoTerminado y actualiza la lista.
             *
             * @param snapshot foto de los datos en ese momento
             */
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<TejidoTerminado> lista = new ArrayList<>();
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    TejidoTerminado tejido = hijo.getValue(TejidoTerminado.class);
                    if (tejido != null) {
                        lista.add(tejido);
                    }
                }
                // Las claves de push() van en orden de creacion, asi que se da vuelta para ver el ultimo primero
                Collections.reverse(lista);
                adapter.actualizar(lista);

                boolean vacio = lista.isEmpty();
                tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
                rvTerminados.setVisibility(vacio ? View.GONE : View.VISIBLE);
            }

            /**
             * Se llama si Firebase no deja leer (por ejemplo por las reglas de seguridad)
             *
             * @param error motivo del fallo
             */
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.w("Firebase", "Fallo de lectura: " + error.getMessage());
                Toast.makeText(TerminadosActivity.this,
                        "No se pudieron leer tus tejidos", Toast.LENGTH_SHORT).show();
            }
        };
        referencia.addValueEventListener(listener);
    }

    /**
     * Deja de escuchar la nube cuando la pantalla ya no se ve, para no gastar memoria
     */
    @Override
    protected void onStop() {
        super.onStop();
        if (referencia != null && listener != null) {
            referencia.removeEventListener(listener);
            listener = null;
        }
    }

    /**
     * Pregunta si de verdad se quiere quitar el tejido y, si dice que si, lo borra de Firebase.
     * La lista se actualiza sola por el listener.
     *
     * @param tejido tejido que se quiere quitar
     */
    private void confirmarQuitar(TejidoTerminado tejido) {
        new AlertDialog.Builder(this)
                .setTitle("Quitar de mis tejidos")
                .setMessage("Se borrará «" + tejido.getNombrePatron() + "» de tu lista. ¿Continuar?")
                .setPositiveButton("Quitar", (dialog, which) ->
                        referencia.child(tejido.getId()).removeValue()
                                .addOnSuccessListener(aVoid ->
                                        Toast.makeText(this, "Tejido eliminado", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "No se pudo eliminar, revisa tu conexión",
                                                Toast.LENGTH_SHORT).show()))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Cierra la base de datos en el hilo secundario, despues de las consultas pendientes,
     * y apaga el executor
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        ejecutor.execute(() -> {
            if (dbHelper != null) {
                dbHelper.close();
            }
        });
        ejecutor.shutdown();
    }
}