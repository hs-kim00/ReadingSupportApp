package com.example.readingsupportapp;

import java.io.Serializable;

public class BookStateSave implements Serializable {
    private Book book;
    private boolean bookModified = false;

    public BookStateSave() {}

    public void setBook(Book book) {
        this.book = book;
    }
    public Book getBook() {
        return book;
    }

    public boolean isBookModified() {
        return bookModified;
    }

    public void setBookModified(boolean bookModified) {
        this.bookModified = bookModified;
    }
}
