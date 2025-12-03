package com.example.readingsupportapp.structure;

import com.example.readingsupportapp.R;

import java.io.Serializable;

public class Book implements Serializable {
    private String title, author, publisher;
    private int imageResId = R.drawable.readingimage, bookId;
    private boolean selected = false;
    private BookStateSave bookStateSave = new BookStateSave();

    // DB용
    public Book(int bookId, String title, String author, String publisher) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
    }

    public Book(String title, String author, String publisher) {
        this.title = title;
        this.author = author;
        this.publisher = publisher;
    }

    public String getTitle() {return title;}
    public String getAuthor() {return author;}
    public String getPublisher() {return publisher;}
    public int getImageResId() {return imageResId;}
    public boolean isSelected() {return selected;}
    public void setSelected(boolean isChecked) {this.selected = isChecked;}
    public void setTitle(String title) {this.title = title;}
    public void setAuthor(String author) {this.author = author;}
    public void setPublisher(String publisher) {this.publisher = publisher;}
    public BookStateSave getBookStateSave() {return bookStateSave;}
    public void setBookStateSave(BookStateSave bookStateSave) {this.bookStateSave = bookStateSave;}
    public int getId() {return bookId;}
    public void setId(int bookId) {this.bookId = bookId;}
}
