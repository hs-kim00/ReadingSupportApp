package com.example.readingsupportapp.fragmentsinviewpager;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.readingsupportapp.DBHelper;
import com.example.readingsupportapp.R;
import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookStateSave;

public class BookInfoFragment extends Fragment {
    private ImageView bookImg;
    private EditText editTitle, editAuthor, editPublisher;
    private Button saveBtn;
    private Book book;
    private BookStateSave bookStateSave;
    private DBHelper dbHelper;
    private int userId;

    public static BookInfoFragment newInstance(int userId, Book book, BookStateSave bookStateSave) {
        BookInfoFragment fragment = new BookInfoFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("book", book);
        bundle.putInt("userId", userId);
        bundle.putSerializable("bookStateSave", bookStateSave);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dbHelper = new DBHelper(getContext());
            userId = getArguments().getInt("userId", -1);
            book = (Book) getArguments().getSerializable("book");
            bookStateSave = (BookStateSave) getArguments().getSerializable("bookStateSave");

            book = dbHelper.getBookInfo(book.getId());
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_info, container, false);
        bookImg = (ImageView) view.findViewById(R.id.bookImgInfoFragment);
        editTitle = (EditText) view.findViewById(R.id.editTextTitleFragment);
        editAuthor = (EditText) view.findViewById(R.id.editTextAuthorFragment);
        editPublisher = (EditText) view.findViewById(R.id.editTextPublisherFragment);
        saveBtn = (Button) view.findViewById(R.id.saveInfoBtn);

        editTitle.setText(book.getTitle());
        editAuthor.setText(book.getAuthor());
        editPublisher.setText(book.getPublisher());


        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String newTitle = editTitle.getText().toString();
                String newAuthor = editAuthor.getText().toString();
                String newPublisher = editPublisher.getText().toString();

                book.setTitle(newTitle);
                book.setAuthor(newAuthor);
                book.setPublisher(newPublisher);

                dbHelper.updateBook(book.getId(), newTitle, newAuthor, newPublisher);
                Toast.makeText(getContext(), "갱신됨", Toast.LENGTH_SHORT).show();
            }
        });

        // Inflate the layout for this fragment
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (book != null) {
            book = dbHelper.getBookInfo(book.getId()); // 최신 정보 가져오기
            editTitle.setText(book.getTitle());
            editAuthor.setText(book.getAuthor());
            editPublisher.setText(book.getPublisher());
        }
    }
}