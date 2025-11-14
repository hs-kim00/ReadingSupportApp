package com.example.readingsupportapp;

public class Book {
    private String title, author, publisher;
    private int imageResId;
    private boolean selected = false;

    public Book(String title, String author, String publisher, int imageResId) {
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.imageResId = imageResId;
    }

    public String getTitle() {return title;}
    public int getImageResId() {return imageResId;}
    public boolean isSelected() {return selected;}
    public void setSelected() {this.selected = true;}
}
