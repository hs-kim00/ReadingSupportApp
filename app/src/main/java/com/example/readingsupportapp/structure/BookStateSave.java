package com.example.readingsupportapp.structure;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;

public class BookStateSave implements Serializable {
    private boolean bookModified = false;
    private Map<String, TimerAndMemoRecord> dailyRecords = new TreeMap<>();
    private boolean recordsModified = false;

    public BookStateSave() {}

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
