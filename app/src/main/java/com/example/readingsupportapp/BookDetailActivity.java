package com.example.readingsupportapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

public class BookDetailActivity extends AppCompatActivity {
    ViewPager2 viewPager;
    BookPagerAdapter adapter;
    BookStateSave bookStateSave;
    private MenuItem backMenuItem;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_exit, menu);

        backMenuItem = menu.findItem(R.id.backButton);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.backButton:
                Intent result = new Intent();
                result.putExtra("bookStateSave", bookStateSave);
                setResult(RESULT_OK, result);
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        Book book = (Book) getIntent().getSerializableExtra("book");
        bookStateSave = new BookStateSave();
        viewPager = (ViewPager2) findViewById(R.id.viewPager);
        adapter = new BookPagerAdapter(this, book, bookStateSave);
        viewPager.setAdapter(adapter);
    }
}