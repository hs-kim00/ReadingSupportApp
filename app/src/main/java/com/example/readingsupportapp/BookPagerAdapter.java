package com.example.readingsupportapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class BookPagerAdapter extends FragmentStateAdapter {
    private Book book;
    public BookPagerAdapter(@NonNull FragmentActivity activity, Book book) {
        super(activity);
        this.book = book;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return BookInfoFragment.newInstance(book);
//            case 1:
//                return new TimerFragment();
//            case 2:
//                return new MemoFragment();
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
        return 1;
    }


}
