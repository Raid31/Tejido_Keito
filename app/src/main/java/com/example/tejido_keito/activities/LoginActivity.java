package com.example.tejido_keito.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tejido_keito.R;
import com.example.tejido_keito.database.KeitoDbHelper;
import com.example.tejido_keito.utils.SessionManager;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pantalla de inicio de sesion. El correo y la contraseña se validan con Firebase Authentication.
 * Cuando Firebase dice que esta bien, se busca al usuario en SQLite (hilo secundario),
 * se guarda la sesion y se abre la biblioteca
 * <p>
 *     si viene desde el registro recibe el extra de correo y lo deja escrito
 * </p>
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etCorreo;
    private EditText etContrasena;
    private KeitoDbHelper dbHelper;
    private SessionManager sesion;
    private FirebaseAuth mAuth;

    // Hilo secundario para las consultas a la base de datos
    private final ExecutorService ejecutor = Executors.newSingleThreadExecutor();

    /**
     * Arma la pantalla del login. al tocar "entrar" revisa que no haya campos vacios,
     * le pide a Firebase que valide la cuenta y si esta bien, guarda la sesion y abre la biblioteca
     *
     * @param savedInstanceState estado anterior de la pantalla, si lo hay (por ejemplo al girar el teléfono)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,  // Evita capturas de pantalla y que se vea el contenido en la lista de apps recientes
                WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.activity_login);

        dbHelper = new KeitoDbHelper(this);
        sesion = new SessionManager(this);
        mAuth = FirebaseAuth.getInstance();

        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        Button btnEntrar = findViewById(R.id.btnEntrar);
        TextView tvIrRegistro = findViewById(R.id.tvIrRegistro);

        // Si venimos del registro, el correo ya aparece escrito
        String correoRegistrado = getIntent().getStringExtra("correo");
        if (correoRegistrado != null) {
            etCorreo.setText(correoRegistrado);
            etContrasena.requestFocus();
        }

        btnEntrar.setOnClickListener(v -> {
            String correo = etCorreo.getText().toString().trim().toLowerCase();
            String contrasena = etContrasena.getText().toString().trim();

            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Completa correo y contraseña", Toast.LENGTH_SHORT).show();
                return;
            }

            // Evita que se toque dos veces mientras se consulta
            btnEntrar.setEnabled(false);

            mAuth.signInWithEmailAndPassword(correo, contrasena)
                    .addOnSuccessListener(this, authResult -> {
                        // Firebase acepto la cuenta. Ahora se busca (o se crea) el usuario en SQLite
                        String nombre = correo.substring(0, correo.indexOf('@'));

                        ejecutor.execute(() -> {
                            long usuarioId = dbHelper.obtenerOCrearUsuario(nombre, correo);

                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }

                                if (usuarioId == -1) {
                                    mAuth.signOut();
                                    btnEntrar.setEnabled(true);
                                    Toast.makeText(this, "No se pudo abrir tu cuenta, intenta de nuevo",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                // Guardar la sesión para que siga abierta al cerrar la app
                                sesion.guardarSesion(usuarioId, correo);

                                // Entrar a la Biblioteca y borrar las pantallas anteriores
                                // así el botón Atrás no vuelve al Login
                                Intent intent = new Intent(LoginActivity.this, BibliotecaActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            });
                        });
                    })
                    .addOnFailureListener(this, e -> {
                        btnEntrar.setEnabled(true);
                        if (e instanceof FirebaseNetworkException) {
                            Toast.makeText(this, "Sin conexión a internet", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Correo o contraseña incorrectos",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        tvIrRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Apaga el hilo secundario y cierra la base de datos
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        ejecutor.shutdown();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}