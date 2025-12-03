package com.example.readingsupportapp.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.readingsupportapp.fragmentsinviewpager.BookInfoFragment;
import com.example.readingsupportapp.fragmentsinviewpager.MemoFragment;
import com.example.readingsupportapp.fragmentsinviewpager.RatingFragment;
import com.example.readingsupportapp.fragmentsinviewpager.TimerFragment;
import com.example.readingsupportapp.fragmentsinviewpager.recordFragment;
import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookStateSave;

public class BookPagerAdapter extends FragmentStateAdapter {
    private Book book;
    private BookStateSave bookStateSave;
    private String format;
    private int userId;

    public BookPagerAdapter(@NonNull FragmentActivity activity, int userId, Book book, BookStateSave bookStateSave, String format) {
        super(activity);
        this.userId = userId;
        this.book = book;
        this.bookStateSave = bookStateSave;
        this.format = format;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return BookInfoFragment.newInstance(userId, book, bookStateSave);
            case 1:
                return RatingFragment.newInstance(userId, book);
            case 2:
                return TimerFragment.newInstance(userId, book, bookStateSave, format);
            case 3:
                return MemoFragment.newInstance(userId, book, bookStateSave, format);
            case 4:
                return recordFragment.newInstance(userId, book, format);
            default:
        }
        return new BookInfoFragment();
    }
    @Override
    public int getItemCount() {
        return 5;
    }
}
