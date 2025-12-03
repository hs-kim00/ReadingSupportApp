package com.example.readingsupportapp.structure;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TimerAndMemoRecord implements Serializable {
    private List<String> readingSessions = new ArrayList<>();
    private List<Memo> memos = new ArrayList<>();

    public TimerAndMemoRecord() {
    }

    public void addSession(String time) {
        readingSessions.add(time);
    }
    public void addMemo(Memo memo) {
        memos.add(memo);
    }

    public List<Memo> getMemos() {return memos;}
    public List<String> getReadingSessions() {return readingSessions;}
}
