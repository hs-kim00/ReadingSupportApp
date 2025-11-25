package com.example.readingsupportapp.maindisplay;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.readingsupportapp.R;
import com.example.readingsupportapp.adapter.BookPagerAdapter;
import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookStateSave;

import java.util.Calendar;

public class BookDetailActivity extends AppCompatActivity {
    ViewPager2 viewPager;
    BookPagerAdapter adapter;
    BookStateSave bookStateSave;
    Book book;
    private MenuItem backMenuItem;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        userId = (int) getIntent().getIntExtra("userId", -1);

        Calendar calendar = Calendar.getInstance();
        String format = calendar.get(Calendar.YEAR) + "-" + (calendar.get(Calendar.MONTH)+1) + "-" + calendar.get(Calendar.DAY_OF_MONTH);

        book = (Book) getIntent().getSerializableExtra("book");
        bookStateSave = book.getBookStateSave();

        viewPager = (ViewPager2) findViewById(R.id.viewPager);
        adapter = new BookPagerAdapter(this, userId, book, bookStateSave, format);
        viewPager.setAdapter(adapter);
    }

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
                result.putExtra("book", book);
                setResult(RESULT_OK, result);
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }
}