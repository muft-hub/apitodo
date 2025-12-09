package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    List<Todo> list;
    Context context;

    public TodoAdapter(Context context, List<Todo> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.title.setText(list.get(position).getTitle());

        // Edit todo
        holder.itemView.setOnClickListener(v -> {
            AlertDialog.Builder dialog = new AlertDialog.Builder(context);
            dialog.setTitle("Edit Tugas");

            final EditText input = new EditText(context);
            input.setText(list.get(position).getTitle());
            input.setSelectAllOnFocus(true);
            dialog.setView(input);

            dialog.setPositiveButton("Update", (d, w) -> {
                String newTitle = input.getText().toString().trim();

                // Validasi input kosong
                if (newTitle.isEmpty()) {
                    Toast.makeText(context, "Judul tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Validasi panjang minimal
                if (newTitle.length() < 3) {
                    Toast.makeText(context, "Judul minimal 3 karakter", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Validasi panjang maksimal
                if (newTitle.length() > 255) {
                    Toast.makeText(context, "Judul maksimal 255 karakter", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Validasi tidak ada perubahan
                if (newTitle.equals(list.get(position).getTitle())) {
                    Toast.makeText(context, "Tidak ada perubahan", Toast.LENGTH_SHORT).show();
                    return;
                }

                updateTodo(position, newTitle);
            });

            dialog.setNegativeButton("Batal", null);
            dialog.show();
        });

        // Delete todo
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Yakin ingin menghapus tugas ini?")
                    .setPositiveButton("Hapus", (dialog, which) -> deleteTodo(position))
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void updateTodo(int position, String newTitle) {
        ApiClient.getService().updateTodo(list.get(position).getId(), newTitle)
                .enqueue(new Callback<BasicResponse>() {
                    @Override
                    public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            if (response.body().status) {
                                list.get(position).setTitle(newTitle);
                                notifyItemChanged(position);
                                Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(context, "Gagal memperbarui tugas", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<BasicResponse> call, Throwable t) {
                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteTodo(int position) {
        ApiClient.getService().deleteTodo(list.get(position).getId())
                .enqueue(new Callback<BasicResponse>() {
                    @Override
                    public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            if (response.body().status) {
                                list.remove(position);
                                notifyItemRemoved(position);
                                notifyItemRangeChanged(position, list.size());
                                Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, response.body().message, Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(context, "Gagal menghapus tugas", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<BasicResponse> call, Throwable t) {
                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}