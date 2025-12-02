package com.example.gamestorekeren;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private RecyclerView rvGames;
    private EditText etSearch;
    private Spinner spGenreFilter;
    private Button btnSearch;
    private FloatingActionButton btnAddGame;
    private GameAdapter gameAdapter;
    private ArrayList<GameModel> gameList;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private int userId;
    private String currentUsername; // Variabel untuk menyimpan nama user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("GameStorePrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId", -1);
        // Ambil username yang disimpan di LoginActivity tadi
        currentUsername = sharedPreferences.getString("username", "");

        initViews();
        setupSpinner();

        // Logika: Hanya username "admin" yang boleh melihat tombol
        if ("admin".equalsIgnoreCase(currentUsername)) {
            btnAddGame.setVisibility(View.VISIBLE); // Admin -> Tombol Muncul
        } else {
            btnAddGame.setVisibility(View.GONE);    // User Biasa -> Tombol Hilang
        }

        // ----------------------------------------

        setupRecyclerView();
        loadGames();

        btnAddGame.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditGameActivity.class);
            startActivity(intent);
        });

        btnSearch.setOnClickListener(v -> searchGames());
    }

    private void initViews() {
        rvGames = findViewById(R.id.rvGames);
        etSearch = findViewById(R.id.etSearch);
        spGenreFilter = findViewById(R.id.spGenreFilter);
        btnSearch = findViewById(R.id.btnSearch);
        btnAddGame = findViewById(R.id.btnAddGame);
    }

    private void setupSpinner() {
        String[] genres = {"All", "Action", "Adventure", "RPG", "Strategy", "Sports", "Racing", "Puzzle"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genres);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGenreFilter.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        rvGames.setLayoutManager(new LinearLayoutManager(this));
        gameList = new ArrayList<>();

        // Cek apakah user ini admin?
        boolean isAdmin = "admin".equalsIgnoreCase(currentUsername);

        // Kirim status 'isAdmin' ke Adapter supaya tombol Edit/Hapus di list bisa diatur
        gameAdapter = new GameAdapter(this, gameList, isAdmin);
        rvGames.setAdapter(gameAdapter);

        // Listener klik (Tetap ada, tapi tombolnya nanti disembunyikan di Adapter)
        gameAdapter.setOnItemClickListener(new GameAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                if (!isAdmin) return; // Pengaman ganda
                GameModel game = gameList.get(position);
                Intent intent = new Intent(MainActivity.this, AddEditGameActivity.class);
                intent.putExtra("GAME_ID", game.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(int position) {
                if (!isAdmin) return; // Pengaman ganda
                GameModel game = gameList.get(position);
                dbHelper.deleteGame(game.getId());
                loadGames();
            }
        });
    }

    private void loadGames() {
        gameList.clear();
        gameList.addAll(dbHelper.getAllGames(userId)); // Load semua game
        gameAdapter.notifyDataSetChanged();
    }

    private void searchGames() {
        String query = etSearch.getText().toString().trim();
        String genre = "All";
        if (spGenreFilter.getSelectedItem() != null) {
            genre = spGenreFilter.getSelectedItem().toString();
        }
        gameList.clear();
        gameList.addAll(dbHelper.searchGames(query, genre, userId));
        gameAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGames();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
            logoutUser();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logoutUser() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
