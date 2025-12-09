package com.unimus.apitodo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText inputTodo;
    Button btnAdd;
    RecyclerView rvTodo;
    TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputTodo = findViewById(R.id.inputTodo);
        btnAdd = findViewById(R.id.btnAdd);
        rvTodo = findViewById(R.id.rvTodo);
        rvTodo.setLayoutManager(new LinearLayoutManager(this));

        loadTodo();
        btnAdd.setOnClickListener(v -> addTodo());
    }

    private void addTodo() {
        String title = inputTodo.getText().toString().trim();

        // Validasi input kosong
        if (title.isEmpty()) {
            Toast.makeText(this, "Judul tidak boleh kosong", Toast.LENGTH_SHORT).show();
            inputTodo.setError("Judul tidak boleh kosong");
            return;
        }

        // Validasi panjang minimal
        if (title.length() < 3) {
            Toast.makeText(this, "Judul minimal 3 karakter", Toast.LENGTH_SHORT).show();
            inputTodo.setError("Judul minimal 3 karakter");
            return;
        }

        // Validasi panjang maksimal
        if (title.length() > 255) {
            Toast.makeText(this, "Judul maksimal 255 karakter", Toast.LENGTH_SHORT).show();
            inputTodo.setError("Judul maksimal 255 karakter");
            return;
        }

        // Disable button saat proses
        btnAdd.setEnabled(false);

        ApiClient.getService().addTodo(title).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                btnAdd.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().status) {
                        inputTodo.setText("");
                        Toast.makeText(MainActivity.this, response.body().message, Toast.LENGTH_SHORT).show();
                        loadTodo();
                    } else {
                        Toast.makeText(MainActivity.this, response.body().message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Gagal menambahkan tugas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                btnAdd.setEnabled(true);
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTodo() {
        ApiClient.getService().getTodo().enqueue(new Callback<TodoResponse>() {
            @Override
            public void onResponse(Call<TodoResponse> call, Response<TodoResponse> r) {
                if (r.isSuccessful() && r.body() != null) {
                    if (r.body().status) {
                        adapter = new TodoAdapter(MainActivity.this, r.body().getData());
                        rvTodo.setAdapter(adapter);
                    } else {
                        Toast.makeText(MainActivity.this, "Gagal memuat data", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Response tidak valid", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TodoResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}