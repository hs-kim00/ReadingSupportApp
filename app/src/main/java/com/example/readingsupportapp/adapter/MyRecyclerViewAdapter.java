package com.example.readingsupportapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.readingsupportapp.R;
import com.example.readingsupportapp.structure.Book;

import java.util.ArrayList;

public class MyRecyclerViewAdapter extends RecyclerView.Adapter<MyRecyclerViewAdapter.BookViewHolder> {
    private ArrayList<Book> books;
    private LayoutInflater mInflater;
    private ItemClickListener mClickListener;
    private boolean deleteMode = false;

    public MyRecyclerViewAdapter(Context context, ArrayList<Book> books) {
        this.mInflater = LayoutInflater.from(context);
        this.books = books;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.book_item, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.imgBook.setImageResource(book.getImageResId());
        holder.bookTitle.setText(book.getTitle());

        holder.checkBoxDelete.setOnCheckedChangeListener(null);
        holder.checkBoxDelete.setChecked(book.isSelected());
        holder.checkBoxDelete.setVisibility(deleteMode ? View.VISIBLE : View.GONE);

        holder.checkBoxDelete.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                books.get(pos).setSelected(isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    public class BookViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        TextView bookTitle;
        ImageView imgBook;
        CheckBox checkBoxDelete;

        BookViewHolder(View itemView) {
            super(itemView);

            bookTitle = itemView.findViewById(R.id.bookTitle);
            imgBook = itemView.findViewById(R.id.bookImg);
            checkBoxDelete = itemView.findViewById(R.id.checkDelete);
            
            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (!deleteMode && mClickListener != null) mClickListener.onBookClick(view, getAdapterPosition());
        }

        @Override
        public boolean onLongClick(View view) {
            if (!deleteMode && mClickListener != null) mClickListener.onBookLongClick(view, getAdapterPosition());
            return true;
        }


    }

    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    public interface ItemClickListener {
        void onBookClick(View view, int position);
        void onBookLongClick(View view, int position);
    }

    public void setDeleteMode(boolean mode) {
        deleteMode = mode;
    }
}