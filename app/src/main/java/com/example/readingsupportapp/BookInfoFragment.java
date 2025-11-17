package com.example.readingsupportapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

public class BookInfoFragment extends Fragment {
    private ImageView bookImg;
    private EditText editTitle, editAuthor, editPublisher;
    private Button saveBtn;

    public static BookInfoFragment newInstance(Book book) {
        BookInfoFragment fragment = new BookInfoFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("book", book);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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

        Book book = (Book) getArguments().getSerializable("book");
        editTitle.setText(book.getTitle());
        editAuthor.setText(book.getAuthor());
        editPublisher.setText(book.getPublisher());


        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String newTitle = editTitle.getText().toString();
                String newAuthor = editAuthor.getText().toString();
                String newPublisher = editPublisher.getText().toString();

                Book updatedBook = (Book) getArguments().getSerializable("book");
                updatedBook.setTitle(newTitle);
                updatedBook.setAuthor(newAuthor);
                updatedBook.setPublisher(newPublisher);

                Bundle bundle = new Bundle();
                bundle.putSerializable("action", "updatedInfo");
                bundle.putSerializable("book", updatedBook);

                // 직접 Activity에 결과 설정 후 종료 (가장 단순 확실)
                getParentFragmentManager().setFragmentResult("editResult", bundle);
                requireActivity().finish();
            }
        });

        // Inflate the layout for this fragment
        return view;
    }
}