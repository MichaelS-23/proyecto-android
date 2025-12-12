package com.example.evidencia02;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.evidencia02.Interfaces.UserApi;
import com.example.evidencia02.User.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String BASE_URL = "http://10.0.2.2:8080/";

    EditText edtxCodigo, edtxNombre, edtxApellido, edtxEmail, edtxNombreUsuario, edtxPassword;
    CheckBox checkBoxAdmin;
    Button btnRegistrar, btnConsultar, btnActualizar, btnEliminar;

    private UserApi userApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        userApi = retrofit.create(UserApi.class);

        // Inicializar vistas
        edtxCodigo = findViewById(R.id.edtxCodigo);
        edtxNombre = findViewById(R.id.edtxNombre);
        edtxApellido = findViewById(R.id.edtxApellido);
        edtxEmail = findViewById(R.id.edtxEmail);
        edtxNombreUsuario = findViewById(R.id.edtxNombreUsuario);
        edtxPassword = findViewById(R.id.edtxPassword);
        checkBoxAdmin = findViewById(R.id.checkBoxAdmin);

        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnConsultar = findViewById(R.id.btnConsultar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);

        // Listeners
        btnRegistrar.setOnClickListener(v -> registrar());
        btnConsultar.setOnClickListener(v -> consultar());
        btnActualizar.setOnClickListener(v -> actualizar());
        btnEliminar.setOnClickListener(v -> eliminar());
    }

    private void registrar() {
        String nombre = edtxNombre.getText().toString().trim();
        String apellido = edtxApellido.getText().toString().trim();
        String email = edtxEmail.getText().toString().trim();
        String username = edtxNombreUsuario.getText().toString().trim();
        String password = edtxPassword.getText().toString().trim();
        boolean admin = checkBoxAdmin.isChecked();

        if (nombre.isEmpty() || apellido.isEmpty() || email.isEmpty() ||
                username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(nombre, apellido, email, username, password, admin);

        Call<User> call = userApi.registrarDatos(user);
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User userCreated = response.body();
                    Toast.makeText(MainActivity.this,
                            "Usuario registrado con ID: " + userCreated.getId(),
                            Toast.LENGTH_LONG).show();
                    limpiarCampos();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Error: " + response.code() + " - " + response.message(),
                            Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Error código: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Error de conexión: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
                Log.e(TAG, "Error registro", t);
            }
        });
    }

    private void consultar() {
        String codigoStr = edtxCodigo.getText().toString().trim();
        if (codigoStr.isEmpty()) {
            Toast.makeText(this, "Ingrese un ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Long id = Long.parseLong(codigoStr);
        Call<User> call = userApi.buscarDatos(id);

        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    edtxNombre.setText(user.getName());
                    edtxApellido.setText(user.getLastname());
                    edtxEmail.setText(user.getEmail());
                    edtxNombreUsuario.setText(user.getUsername());
                    checkBoxAdmin.setChecked(user.isAdmin());
                    Toast.makeText(MainActivity.this, "Usuario encontrado", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Usuario no encontrado: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error consulta", t);
            }
        });
    }

    private void actualizar() {
        String codigoStr = edtxCodigo.getText().toString().trim();
        if (codigoStr.isEmpty()) {
            Toast.makeText(this, "Ingrese un ID para actualizar", Toast.LENGTH_SHORT).show();
            return;
        }

        Long id = Long.parseLong(codigoStr);
        String nombre = edtxNombre.getText().toString().trim();
        String apellido = edtxApellido.getText().toString().trim();
        String email = edtxEmail.getText().toString().trim();
        String username = edtxNombreUsuario.getText().toString().trim();
        boolean admin = checkBoxAdmin.isChecked();

        if (nombre.isEmpty() || apellido.isEmpty() || email.isEmpty() || username.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(nombre, apellido, email, username, null, admin);

        Call<User> call = userApi.actualizarDatos(id, user);
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this,
                            "Usuario actualizado correctamente",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Error al actualizar: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error actualizar", t);
            }
        });
    }

    private void eliminar() {
        String codigoStr = edtxCodigo.getText().toString().trim();
        if (codigoStr.isEmpty()) {
            Toast.makeText(this, "Ingrese un ID para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        Long id = Long.parseLong(codigoStr);
        Call<Void> call = userApi.eliminarDatos(id);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this,
                            "Usuario eliminado",
                            Toast.LENGTH_SHORT).show();
                    limpiarCampos();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Error al eliminar: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error eliminar", t);
            }
        });
    }

    private void limpiarCampos() {
        edtxCodigo.setText("");
        edtxNombre.setText("");
        edtxApellido.setText("");
        edtxEmail.setText("");
        edtxNombreUsuario.setText("");
        edtxPassword.setText("");
        checkBoxAdmin.setChecked(false);
    }
}