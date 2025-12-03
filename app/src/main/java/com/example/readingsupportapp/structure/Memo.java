package com.example.readingsupportapp.structure;

import java.io.Serializable;

public class Memo implements Serializable {
    int memoId;
    private int page;
    private String memo;
    private boolean isSelected = false;

    public Memo(int page, String memo) {
        this.page = page;
        this.memo = memo;
    }

    public Memo(int memoId, int page, String memo) {
        this.memoId = memoId;
        this.page = page;
        this.memo = memo;
    }

    public void setMemo(String memo) {this.memo = memo;}
    public String getMemo() {return memo;}

    public void setPage(int page) {this.page = page;}
    public int getPage() {return page;}

    public boolean isSelected() {return isSelected;}
    public void setSelected(boolean isChecked) {this.isSelected = isChecked;}

    public void setMemoId(int memoId) {this.memoId = memoId;}
    public int getMemoId() {return memoId;}
}