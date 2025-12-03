package com.example.readingsupportapp.maindisplay;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.readingsupportapp.DBHelper;
import com.example.readingsupportapp.R;
import com.example.readingsupportapp.adapter.MyRecyclerViewAdapter;
import com.example.readingsupportapp.structure.Book;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements MyRecyclerViewAdapter.ItemClickListener {
    private MyRecyclerViewAdapter adapter;
    private RecyclerView recyclerView;
    private ArrayList<Book> bookList = new ArrayList<>();
    private DBHelper dbHelper;
    private boolean deleteMode = false;
    private MenuItem deleteMenuItem;
    private int selectedIndex = -1, userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);

        dbHelper = new DBHelper(this);
        userId = getIntent().getIntExtra("user_id", -1);
        bookList = dbHelper.getAllBooks(userId);

        recyclerView = findViewById(R.id.recylerViewBook);
        int columns = 2;
        recyclerView.setLayoutManager(new GridLayoutManager(this, columns));

        adapter = new MyRecyclerViewAdapter(this, bookList);
        adapter.setClickListener(this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        bookList.clear();
        bookList.addAll(dbHelper.getAllBooks(userId));
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.mymenu, menu);

        deleteMenuItem = menu.findItem(R.id.delete_book);
        deleteMenuItem.setVisible(false);
        deleteMenuItem.setEnabled(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.add_book:
                addBookItem();
                return true;
            case R.id.delete_book_mode:
                toggleDeleteMode();
                return true;
            case R.id.delete_book:
                deleteSelectBooks();
                return true;
            default:
        }
        return super.onOptionsItemSelected(item);
    }

    public void addBookItem() {
        final Dialog insertBookInfo = new Dialog(this);
        insertBookInfo.setContentView(R.layout.book_info_input_dialog);
        insertBookInfo.setTitle("책 정보 입력");

        EditText editBookName = (EditText) insertBookInfo.findViewById(R.id.bookName);
        EditText editAuthor = (EditText) insertBookInfo.findViewById(R.id.author);
        EditText editPublisher = (EditText) insertBookInfo.findViewById(R.id.publisher);
        Button addBookButton = (Button) insertBookInfo.findViewById(R.id.infoInsertButton);

        addBookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String title = editBookName.getText().toString();
                String author = editAuthor.getText().toString();
                String publisher = editPublisher.getText().toString();

                if (title.trim().length() == 0) {
                    editBookName.setError("책 제목을 필수로 입력해주세요.");
                } else {
                    Book newBook = new Book(title, author, publisher);
                    long newId = dbHelper.insertBook(newBook, userId);
                    newBook.setId((int) newId);

                    bookList.add(newBook);
                    adapter.notifyItemInserted(bookList.size() - 1);
                    Toast.makeText(getApplicationContext(), "책을 등록하셨습니다.", Toast.LENGTH_SHORT).show();
                    insertBookInfo.dismiss();
                }
            }
        });

        insertBookInfo.show();
    }

    public void toggleDeleteMode() {
        deleteMode = !deleteMode;

        adapter.setDeleteMode(deleteMode);
        adapter.notifyDataSetChanged();

        if (deleteMode) {
            deleteMenuItem.setVisible(true);
            deleteMenuItem.setEnabled(true);
            Toast.makeText(this, "삭제할 책을 선택해주세요.", Toast.LENGTH_SHORT).show();
        }
        else {
            deleteMenuItem.setVisible(false);
            deleteMenuItem.setEnabled(false);
            Toast.makeText(this, "책 삭제 모드 종료", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteSelectBooks() {
        ArrayList<Book> removeBookList = new ArrayList<>();
        for (Book b : bookList) {
            if (b.isSelected()) {
                removeBookList.add(b);
                dbHelper.deleteBook(b.getId());
            }
        }
        bookList.removeAll(removeBookList);
        adapter.notifyDataSetChanged();

        Toast.makeText(this, "선택한 책을 삭제하였습니다.", Toast.LENGTH_SHORT).show();

        toggleDeleteMode();
    }

    @Override
    public void onBookClick(View view, int position) {
        selectedIndex = position;
        // 책 클릭했을 때 동작
        Toast.makeText(this, "책 클릭됨: " + bookList.get(position).getTitle(), Toast.LENGTH_SHORT).show();
        Book clickedBook = bookList.get(position);

        // 상세 페이지로 이동
        Intent intent = new Intent(this, BookDetailActivity.class);
        intent.putExtra("book", clickedBook);
        intent.putExtra("userId", userId);

        startActivity(intent);
    }

    @Override
    public void onBookLongClick(View view, int position) {
        // 책 롱클릭했을 때 동작
        Toast.makeText(this, "롱클릭됨: " + bookList.get(position).getTitle(), Toast.LENGTH_SHORT).show();

        toggleDeleteMode();
    }
}