package com.example.readingsupportapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class BookPagerAdapter extends FragmentStateAdapter {
    private Book book;
    private BookStateSave bookStateSave;
    public BookPagerAdapter(@NonNull FragmentActivity activity, Book book, BookStateSave bookStateSave) {
        super(activity);
        this.book = book;
        this.bookStateSave = bookStateSave;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return BookInfoFragment.newInstance(book, bookStateSave);
            case 1:
                return TimerFragment.newInstance(bookStateSave);
            case 2:
                return MemoFragment.newInstance(bookStateSave);
//            case 3:
//                return new EvaluateFragment();
//            case 4:
//                return new StatsFragment();
            default:
        }
        return new BookInfoFragment();
    }
    @Override
    public int getItemCount() {
        return 3;
    }


}
