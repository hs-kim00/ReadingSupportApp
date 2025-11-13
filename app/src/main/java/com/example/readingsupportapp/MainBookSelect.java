package com.example.readingsupportapp;

import android.app.Dialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class MainBookSelect extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_book_select);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.mymenu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.add_book:
                addBookItem();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void addBookItem() {
        final Dialog insertBookInfo = new Dialog(this);
        insertBookInfo.setContentView(R.layout.book_info_input_dialog);
        insertBookInfo.setTitle("책 정보 입력");

    }
}