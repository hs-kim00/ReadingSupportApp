package com.example.readingsupportapp.structure;

import java.io.Serializable;

public class Memo implements Serializable {
    private int page;
    private String memo;
    private boolean isSelected = false;

    public Memo(int page, String memo) {
        this.page = page;
        this.memo = memo;
    }

    public String getMemo() {return memo;}
    public int getPage() {return page;}
    public boolean isSelected() {return isSelected;}
    public void setSelected(boolean isChecked) {this.isSelected = isChecked;}
    public void setMemo(String memo) {this.memo = memo;}
    public void setPage(int page) {this.page = page;}
}