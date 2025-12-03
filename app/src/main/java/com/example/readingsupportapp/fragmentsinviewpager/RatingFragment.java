package com.example.readingsupportapp.fragmentsinviewpager;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import com.example.readingsupportapp.DBHelper;
import com.example.readingsupportapp.R;
import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookReview;
import com.example.readingsupportapp.structure.BookStateSave;

import java.security.KeyStore;

public class RatingFragment extends Fragment {
    private DBHelper dbHelper;
    private Book book;
    private int userId;
    private RatingBar bookRatingBar;
    private EditText beforeReading, afterReading;
    private BookReview bookReview;
    private Button saveBtn;

    public RatingFragment() {
        // Required empty public constructor
    }

    public static RatingFragment newInstance(int userId, Book book) {
        RatingFragment fragment = new RatingFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("userId", userId);
        bundle.putSerializable("book", book);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new DBHelper(getContext());

        if (getArguments() != null) {
            book = (Book) getArguments().getSerializable("book");
            userId = (int) getArguments().getInt("userId");
            bookReview = dbHelper.getBooksRating(userId, book.getId());
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rating, container, false);
        beforeReading = (EditText) view.findViewById(R.id.beforeReadingEditText);
        afterReading = (EditText) view.findViewById(R.id.afterReadingEditText);
        saveBtn = (Button) view.findViewById(R.id.saveRatingBtn);
        saveBtn.setOnClickListener(saveRating);
        bookRatingBar = (RatingBar) view.findViewById(R.id.bookRatingbar);

        if (bookReview != null) {
            beforeReading.setText(bookReview.getBeforeReading());
            beforeReading.setEnabled(false);

            afterReading.setText(bookReview.getAfterReading());
            afterReading.setEnabled(true);

            bookRatingBar.setRating(bookReview.getRatingScore());
            bookRatingBar.setIsIndicator(false);
        }
        else{
            beforeReading.setEnabled(true);
            afterReading.setEnabled(false);
            bookRatingBar.setIsIndicator(true);
        }
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        bookReview = dbHelper.getBooksRating(userId, book.getId());

        if (bookReview != null && !android.text.TextUtils.isEmpty(bookReview.getBeforeReading())) {
            beforeReading.setText(bookReview.getBeforeReading());
            beforeReading.setEnabled(false);

            afterReading.setText(bookReview.getAfterReading());
            afterReading.setEnabled(true);

            bookRatingBar.setRating(bookReview.getRatingScore());
            bookRatingBar.setIsIndicator(false);
        } else {
            beforeReading.setEnabled(true);
            afterReading.setEnabled(false);
            bookRatingBar.setIsIndicator(true);
            beforeReading.setText("");
            afterReading.setText("");
            bookRatingBar.setRating(0);
        }
    }

    private View.OnClickListener saveRating = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            // 감상문 프래그먼트에 아무것도 없는 경우 => 독서 감상 전 생각 입력 우선 작성.
            if (bookReview == null) {
                // 독서 전 생각 텍스트
                String beforeText = beforeReading.getText().toString().trim();
                if (beforeText.isEmpty()) {
                    Toast.makeText(requireContext(), "독서 전 생각을 먼저 적어주세요.", Toast.LENGTH_SHORT).show();
                    return;
                }

                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(requireContext());
                alertDialogBuilder.setMessage("먼저 독서 감상 전 생각을 적으셨나요?\n" +
                        "예를 누를 시 저장되며 수정이 불가능하니 주의해주세요.");
                alertDialogBuilder.setPositiveButton("예", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dbHelper.setBooksRating(userId, book.getId(), beforeText);
                        bookReview = dbHelper.getBooksRating(userId, book.getId());
                        Toast.makeText(requireContext(), "독서 감상 전 기록이 저장되었습니다.", Toast.LENGTH_SHORT).show();

                        beforeReading.setEnabled(false);
                        afterReading.setEnabled(true);
                        bookRatingBar.setIsIndicator(false);
                    }
                });
                alertDialogBuilder.setNegativeButton("아니오", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Toast.makeText(requireContext(), "저장이 취소되었습니다.", Toast.LENGTH_SHORT).show();
                    }
                });
                AlertDialog alertDialog = alertDialogBuilder.create();
                alertDialog.show();
            }
            else {
                // 독서 후 감상 텍스트
                String afterText = afterReading.getText().toString().trim();
                // 별점
                float bookRating = bookRatingBar.getRating();

                dbHelper.updateBookRating(bookReview.getRatingId(), bookRating, afterText);
                Toast.makeText(requireContext(), "독서 후 감상이 저장되었습니다.", Toast.LENGTH_SHORT).show();
            }
        }
    };
}