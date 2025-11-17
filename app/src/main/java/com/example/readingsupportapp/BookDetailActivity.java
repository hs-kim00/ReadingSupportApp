package com.example.readingsupportapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

public class BookDetailActivity extends AppCompatActivity {
    ViewPager2 viewPager;
    BookPagerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        Book book = (Book) getIntent().getSerializableExtra("book");
        viewPager = (ViewPager2) findViewById(R.id.viewPager);

        adapter = new BookPagerAdapter(this, book);
        viewPager.setAdapter(adapter);

        getSupportFragmentManager().setFragmentResultListener("editResult", this,
                (requestKey, bundle) -> {
                    Intent result = new Intent();
                    result.putExtra("book", bundle.getSerializable("book"));
                    result.putExtra("action", bundle.getSerializable("action"));
                    setResult(RESULT_OK, result);
                    finish();
                });
    }
}