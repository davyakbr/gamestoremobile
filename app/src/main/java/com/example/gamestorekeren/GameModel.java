package com.example.gamestorekeren;

public class GameModel {
    private int id;
    private String title;
    private String genre;
    private double price;
    private String description;

    // Tambahan field baru sesuai Activity kamu
    private float rating;
    private String developer;
    private String size;
    private String thumbnail;
    private String additionalImages;

    public GameModel() {
    }

    // Getter dan Setter Lengkap
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getDeveloper() { return developer; }
    public void setDeveloper(String developer) { this.developer = developer; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public String getAdditionalImages() { return additionalImages; }
    public void setAdditionalImages(String additionalImages) { this.additionalImages = additionalImages; }
}
