package com.example.gamestorekeren;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "GameStore.db";
    // SAYA NAIKKAN VERSION JADI 3 AGAR DB DI-RESET OTOMATIS UNTUK NAMBAH KOLOM BARU
    private static final int DATABASE_VERSION = 3;

    // Tabel User
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";

    // Tabel Game
    private static final String TABLE_GAMES = "games";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_GENRE = "genre";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_CREATOR_ID = "creator_id";

    // KOLOM BARU
    private static final String COLUMN_RATING = "rating";
    private static final String COLUMN_DEVELOPER = "developer";
    private static final String COLUMN_SIZE = "size";
    private static final String COLUMN_THUMBNAIL = "thumbnail";
    private static final String COLUMN_ADDITIONAL_IMAGES = "additional_images";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USERNAME + " TEXT, " +
                COLUMN_PASSWORD + " TEXT)";
        db.execSQL(createUserTable);

        // Tabel Game dengan kolom lengkap
        String createGameTable = "CREATE TABLE " + TABLE_GAMES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_GENRE + " TEXT, " +
                COLUMN_PRICE + " REAL, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_RATING + " REAL, " +
                COLUMN_DEVELOPER + " TEXT, " +
                COLUMN_SIZE + " TEXT, " +
                COLUMN_THUMBNAIL + " TEXT, " +
                COLUMN_ADDITIONAL_IMAGES + " TEXT, " +
                COLUMN_CREATOR_ID + " INTEGER)";
        db.execSQL(createGameTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GAMES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- LOGIKA USER ---
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " +
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean checkUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_USERNAME + "=?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public void addUser(UserModel user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, user.getUsername());
        values.put(COLUMN_PASSWORD, user.getPassword());
        db.insert(TABLE_USERS, null, values);
        db.close();
    }

    public int getUserId(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_USER_ID + " FROM " + TABLE_USERS +
                " WHERE " + COLUMN_USERNAME + "=?", new String[]{username});
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            cursor.close();
            return id;
        }
        cursor.close();
        return -1;
    }

    // --- LOGIKA GAME ---

    // Ubah return jadi long agar sesuai Activity
    public long addGame(GameModel game, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, game.getTitle());
        values.put(COLUMN_GENRE, game.getGenre());
        values.put(COLUMN_PRICE, game.getPrice());
        values.put(COLUMN_DESCRIPTION, game.getDescription());

        // Masukkan data baru
        values.put(COLUMN_RATING, game.getRating());
        values.put(COLUMN_DEVELOPER, game.getDeveloper());
        values.put(COLUMN_SIZE, game.getSize());
        values.put(COLUMN_THUMBNAIL, game.getThumbnail());
        values.put(COLUMN_ADDITIONAL_IMAGES, game.getAdditionalImages());

        values.put(COLUMN_CREATOR_ID, userId);

        long id = db.insert(TABLE_GAMES, null, values);
        db.close();
        return id;
    }

    public ArrayList<GameModel> getAllGames(int userId) {
        ArrayList<GameModel> gameList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GAMES, null);

        if (cursor.moveToFirst()) {
            do {
                gameList.add(mapCursorToGame(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return gameList;
    }

    public ArrayList<GameModel> searchGames(String query, String genre, int userId) {
        ArrayList<GameModel> gameList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_GAMES + " WHERE " + COLUMN_TITLE + " LIKE ?";
        ArrayList<String> argsList = new ArrayList<>();
        argsList.add("%" + query + "%");

        if (!genre.equals("All")) {
            sql += " AND " + COLUMN_GENRE + " = ?";
            argsList.add(genre);
        }

        String[] args = argsList.toArray(new String[0]);
        Cursor cursor = db.rawQuery(sql, args);

        if (cursor.moveToFirst()) {
            do {
                gameList.add(mapCursorToGame(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return gameList;
    }

    // FUNGSI PENTING: getGameById (Sesuai permintaan Activity)
    public GameModel getGameById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GAMES + " WHERE " + COLUMN_ID + "=?", new String[]{String.valueOf(id)});

        if (cursor != null && cursor.moveToFirst()) {
            GameModel game = mapCursorToGame(cursor);
            cursor.close();
            return game;
        }
        return null;
    }

    // Ubah return jadi int (jumlah baris terupdate)
    public int updateGame(GameModel game) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, game.getTitle());
        values.put(COLUMN_GENRE, game.getGenre());
        values.put(COLUMN_PRICE, game.getPrice());
        values.put(COLUMN_DESCRIPTION, game.getDescription());

        // Update data baru
        values.put(COLUMN_RATING, game.getRating());
        values.put(COLUMN_DEVELOPER, game.getDeveloper());
        values.put(COLUMN_SIZE, game.getSize());
        values.put(COLUMN_THUMBNAIL, game.getThumbnail());
        values.put(COLUMN_ADDITIONAL_IMAGES, game.getAdditionalImages());

        int rows = db.update(TABLE_GAMES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(game.getId())});
        db.close();
        return rows;
    }

    public void deleteGame(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_GAMES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Helper method biar codingan rapi
    private GameModel mapCursorToGame(Cursor cursor) {
        GameModel game = new GameModel();
        game.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        game.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
        game.setGenre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE)));
        game.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)));
        game.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));

        // Ambil data baru (dengan pengecekan null safe standar)
        int idxRating = cursor.getColumnIndex(COLUMN_RATING);
        if(idxRating != -1) game.setRating(cursor.getFloat(idxRating));

        int idxDev = cursor.getColumnIndex(COLUMN_DEVELOPER);
        if(idxDev != -1) game.setDeveloper(cursor.getString(idxDev));

        int idxSize = cursor.getColumnIndex(COLUMN_SIZE);
        if(idxSize != -1) game.setSize(cursor.getString(idxSize));

        int idxThumb = cursor.getColumnIndex(COLUMN_THUMBNAIL);
        if(idxThumb != -1) game.setThumbnail(cursor.getString(idxThumb));

        int idxImages = cursor.getColumnIndex(COLUMN_ADDITIONAL_IMAGES);
        if(idxImages != -1) game.setAdditionalImages(cursor.getString(idxImages));

        return game;
    }

    public boolean addUser(String username, String password, String email) {
        return false;
    }
}
