package com.example.gamestorekeren;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class AddEditGameActivity extends AppCompatActivity {
    private EditText etTitle, etDescription, etPrice, etRating, etDeveloper, etSize;
    private Spinner spGenre;
    private ImageView ivThumbnail;
    private Button btnPickThumbnail, btnPickAdditionalImages, btnSave;
    private List<String> additionalImages;
    private String thumbnailPath = "";
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private int userId;
    private int gameId = -1;
    private static final int PICK_THUMBNAIL_REQUEST = 100;
    private static final int PICK_ADDITIONAL_IMAGES_REQUEST = 101;

    // Daftar genre hardcoded biar aman
    private final String[] GENRES_LIST = {"Action", "Adventure", "Puzzle", "Horror", "Casual",
            "Fighting", "Strategy", "RPG", "Sports", "Simulation"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_game);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("GameStorePrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId", -1);
        additionalImages = new ArrayList<>();

        initViews();
        setupGenreSpinner();

        // Check if editing existing game
        gameId = getIntent().getIntExtra("GAME_ID", -1);
        if (gameId != -1) {
            setTitle("Edit Game");
            loadGameData();
        } else {
            setTitle("Add New Game");
        }

        btnPickThumbnail.setOnClickListener(v -> pickImage(PICK_THUMBNAIL_REQUEST));
        btnPickAdditionalImages.setOnClickListener(v -> pickImage(PICK_ADDITIONAL_IMAGES_REQUEST));
        btnSave.setOnClickListener(v -> saveGame());
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etRating = findViewById(R.id.etRating);
        etDeveloper = findViewById(R.id.etDeveloper);
        etSize = findViewById(R.id.etSize);
        spGenre = findViewById(R.id.spGenre);
        ivThumbnail = findViewById(R.id.ivThumbnail);
        btnPickThumbnail = findViewById(R.id.btnPickThumbnail);
        btnPickAdditionalImages = findViewById(R.id.btnPickAdditionalImages);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupGenreSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, GENRES_LIST);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGenre.setAdapter(adapter);
    }

    private void pickImage(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), requestCode);
    }

    private void loadGameData() {
        // Method ini sekarang sudah ada di DatabaseHelper
        GameModel game = dbHelper.getGameById(gameId);

        if (game != null) {
            etTitle.setText(game.getTitle());
            etDescription.setText(game.getDescription());
            etPrice.setText(String.valueOf(game.getPrice()));
            etRating.setText(String.valueOf(game.getRating()));
            etDeveloper.setText(game.getDeveloper());
            etSize.setText(game.getSize());

            // Set genre spinner
            String genre = game.getGenre();
            if (genre != null) {
                for (int i = 0; i < GENRES_LIST.length; i++) {
                    if (GENRES_LIST[i].equals(genre)) {
                        spGenre.setSelection(i);
                        break;
                    }
                }
            }

            thumbnailPath = game.getThumbnail();
            if (thumbnailPath != null && !thumbnailPath.isEmpty()) {
                try {
                    ivThumbnail.setImageURI(Uri.parse(thumbnailPath));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (game.getAdditionalImages() != null && !game.getAdditionalImages().isEmpty()) {
                String[] images = game.getAdditionalImages().split(",");
                for (String img : images) {
                    additionalImages.add(img);
                }
            }
        }
    }

    private void saveGame() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String ratingStr = etRating.getText().toString().trim();
        String developer = etDeveloper.getText().toString().trim();
        String size = etSize.getText().toString().trim();
        String genre = spGenre.getSelectedItem().toString();

        if (title.isEmpty() || priceStr.isEmpty() || ratingStr.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            float rating = Float.parseFloat(ratingStr);

            if (rating < 0 || rating > 5) {
                Toast.makeText(this, "Rating must be between 0 and 5", Toast.LENGTH_SHORT).show();
                return;
            }

            GameModel game = new GameModel();
            game.setTitle(title);
            game.setDescription(description);
            game.setGenre(genre);
            game.setPrice(price);
            game.setRating(rating);
            game.setDeveloper(developer);
            game.setSize(size);
            game.setThumbnail(thumbnailPath);

            StringBuilder additionalImagesStr = new StringBuilder();
            for (int i = 0; i < additionalImages.size(); i++) {
                additionalImagesStr.append(additionalImages.get(i));
                if (i < additionalImages.size() - 1) {
                    additionalImagesStr.append(",");
                }
            }
            game.setAdditionalImages(additionalImagesStr.toString());

            if (gameId == -1) {
                // Add new game (sekarang return long)
                long result = dbHelper.addGame(game, userId);
                if (result != -1) {
                    Toast.makeText(this, "Game added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add game", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Update existing game (sekarang return int)
                game.setId(gameId);
                int result = dbHelper.updateGame(game);
                if (result > 0) {
                    Toast.makeText(this, "Game updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update game", Toast.LENGTH_SHORT).show();
                }
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for price and rating", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();

            if (uri != null) {
                // Ambil permission agar gambar tetap bisa diakses walau aplikasi restart
                try {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException e) {
                    // Abaikan jika tidak bisa ambil permission persistent
                }

                if (requestCode == PICK_THUMBNAIL_REQUEST) {
                    thumbnailPath = uri.toString();
                    ivThumbnail.setImageURI(uri);
                    Toast.makeText(this, "Thumbnail selected", Toast.LENGTH_SHORT).show();
                } else if (requestCode == PICK_ADDITIONAL_IMAGES_REQUEST) {
                    additionalImages.add(uri.toString());
                    Toast.makeText(this, "Additional image added! Total: " + additionalImages.size(), Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}
