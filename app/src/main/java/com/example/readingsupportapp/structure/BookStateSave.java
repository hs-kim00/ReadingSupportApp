package com.example.readingsupportapp.structure;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;

public class BookStateSave implements Serializable {
    private Map<String, TimerAndMemoRecord> dailyRecords = new TreeMap<>();


    public BookStateSave() {
    }

    public void setDailyRecords(String calendar, TimerAndMemoRecord record) {
        this.dailyRecords.put(calendar, record);
    }

    public Map<String, TimerAndMemoRecord> getDailyRecords() {
        return dailyRecords;
    }
}
