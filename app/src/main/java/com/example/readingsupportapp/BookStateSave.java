package com.example.readingsupportapp;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;

public class BookStateSave implements Serializable {
    private Book book;
    private boolean bookModified = false;
    private Map<String, TimerAndMemoRecord> dailyRecords = new TreeMap<>();
    private boolean recordsModified = false;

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

    public void setDailyRecords(String calendar, TimerAndMemoRecord record) {
        this.dailyRecords.put(calendar, record);
    }
    public Map<String, TimerAndMemoRecord> getDailyRecords() {
        return dailyRecords;
    }

    public boolean isRecordsModified() {return recordsModified;}
    public void setRecordsModified(boolean recordsModified) {this.recordsModified = recordsModified;}
}
