package com.example.gamestorekeren;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private Context context;
    private ArrayList<GameModel> gameList;
    private OnItemClickListener listener;
    private boolean isAdmin;

    public interface OnItemClickListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public GameAdapter(Context context, ArrayList<GameModel> gameList, boolean isAdmin) {
        this.context = context;
        this.gameList = gameList;
        this.isAdmin = isAdmin;
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Pastikan nama layout di sini (item_game) sama dengan nama file XML kamu!
        View view = LayoutInflater.from(context).inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        GameModel game = gameList.get(position);

        holder.tvTitle.setText(game.getTitle());
        holder.tvGenre.setText(game.getGenre());
        holder.tvPrice.setText("Rp " + game.getPrice());

        // Logika Admin: Sembunyikan tombol jika bukan admin
        if (isAdmin) {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
        } else {
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return gameList.size();
    }

    public static class GameViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvGenre, tvPrice;
        ImageView imgGame;
        ImageButton btnEdit, btnDelete;

        public GameViewHolder(@NonNull View itemView, final OnItemClickListener listener) {
            super(itemView);
            // ID INI SEKARANG SUDAH COCOK DENGAN XML DI ATAS
            tvTitle = itemView.findViewById(R.id.tvGameTitle);
            tvGenre = itemView.findViewById(R.id.tvGameGenre);
            tvPrice = itemView.findViewById(R.id.tvGamePrice);
            imgGame = itemView.findViewById(R.id.imgGame);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onEditClick(position);
                    }
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(position);
                    }
                }
            });
        }
    }
}
