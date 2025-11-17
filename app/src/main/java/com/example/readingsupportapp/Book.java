package com.example.readingsupportapp;

import java.io.Serializable;

public class Book implements Serializable {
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
    public String getAuthor() {return author;}
    public String getPublisher() {return publisher;}
    public int getImageResId() {return imageResId;}
    public boolean isSelected() {return selected;}
    public void setSelected(boolean isChecked) {this.selected = true;}
    public void setTitle(String title) {this.title = title;}
    public void setAuthor(String author) {this.author = author;}
    public void setPublisher(String publisher) {this.publisher = publisher;}
}
