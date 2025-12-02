package com.example.gamestorekeren;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.Arrays;

public class GameDetailActivity extends AppCompatActivity {
    private ImageView ivGameThumbnail;
    private TextView tvGameTitle, tvGameDescription, tvGameGenre, tvGamePrice;
    private TextView tvGameRating, tvGameDeveloper, tvGameSize;
    private RecyclerView rvAdditionalImages;
    private AdditionalImagesAdapter additionalImagesAdapter;
    private DatabaseHelper dbHelper;
    private int gameId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_detail);

        dbHelper = new DatabaseHelper(this);
        gameId = getIntent().getIntExtra("GAME_ID", -1);

        initViews();
        loadGameDetails();
    }

    private void initViews() {
        ivGameThumbnail = findViewById(R.id.ivGameThumbnail);
        tvGameTitle = findViewById(R.id.tvGameTitle);
        tvGameDescription = findViewById(R.id.tvGameDescription);
        tvGameGenre = findViewById(R.id.tvGameGenre);
        tvGamePrice = findViewById(R.id.tvGamePrice);
        tvGameRating = findViewById(R.id.tvGameRating);
        tvGameDeveloper = findViewById(R.id.tvGameDeveloper);
        tvGameSize = findViewById(R.id.tvGameSize);
        rvAdditionalImages = findViewById(R.id.rvAdditionalImages);

        // Setup additional images recyclerview
        rvAdditionalImages.setLayoutManager(new LinearLayoutManager(this,
                LinearLayoutManager.HORIZONTAL, false));
        additionalImagesAdapter = new AdditionalImagesAdapter(this, new ArrayList<>());
        rvAdditionalImages.setAdapter(additionalImagesAdapter);
    }

    private void loadGameDetails() {
        if (gameId == -1) {
            finish();
            return;
        }

        GameModel game = dbHelper.getGameById(gameId);
        if (game != null) {
            tvGameTitle.setText(game.getTitle());
            tvGameDescription.setText(game.getDescription());
            tvGameGenre.setText(game.getGenre());
            tvGamePrice.setText(String.format("$%.2f", game.getPrice()));
            tvGameRating.setText(String.valueOf(game.getRating()));
            tvGameDeveloper.setText(game.getDeveloper());
            tvGameSize.setText(game.getSize());

            // Load thumbnail
            if (game.getThumbnail() != null && !game.getThumbnail().isEmpty()) {
                Glide.with(this)
                        .load(game.getThumbnail())
                        .placeholder(R.drawable.ic_game)
                        .into(ivGameThumbnail);
            }

            // Load additional images
            if (game.getAdditionalImages() != null && !game.getAdditionalImages().isEmpty()) {
                String[] images = game.getAdditionalImages().split(",");
                additionalImagesAdapter.setImages(Arrays.asList(images));
            }
        }
    }
}