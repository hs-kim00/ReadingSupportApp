package com.example.readingsupportapp.fragmentsinviewpager;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.readingsupportapp.DBHelper;
import com.example.readingsupportapp.R;
import com.example.readingsupportapp.adapter.MyRecyclerViewMemoAdapter;
import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookStateSave;
import com.example.readingsupportapp.structure.Memo;
import com.example.readingsupportapp.structure.TimerAndMemoRecord;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MemoFragment extends Fragment implements MyRecyclerViewMemoAdapter.ItemClickListener {

    private MyRecyclerViewMemoAdapter adapter;
    private RecyclerView recyclerView;
    private ArrayList<Memo> memoArrayList = new ArrayList<>();
    private boolean deleteMode = false;
    private FloatingActionButton floatingActionButton;
    private Button deleteBtn;
    private BookStateSave bookStateSave;
    private String format;
    private DBHelper dbHelper;
    private Book book;
    private int userId;

    public MemoFragment() {
        // Required empty public constructor
    }

    public static MemoFragment newInstance(int userId, Book book, BookStateSave bookStateSave, String format) {
        MemoFragment fragment = new MemoFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("book", book);
        bundle.putSerializable("bookStateSave", bookStateSave);
        bundle.putString("format", format);
        bundle.putInt("userId", userId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new DBHelper(getContext());

        if (getArguments() != null) {
            book = (Book) getArguments().getSerializable("book");
            bookStateSave = (BookStateSave) getArguments().getSerializable("bookStateSave");
            userId = getArguments().getInt("userId");
            format = getArguments().getString("format");
        }

        loadMemosFromDB(); // Fragment 생성 시 기존 메모 초기 로드
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_memo, container, false);

        recyclerView = view.findViewById(R.id.recylerViewMemo);
        floatingActionButton = view.findViewById(R.id.floatingActionButton);
        deleteBtn = view.findViewById(R.id.deleteBtn);

        deleteBtn.setOnClickListener(v -> deleteSelectMemos());
        floatingActionButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), MemoWindows.class);
            getSubActivityResult.launch(intent);
        });

        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        adapter = new MyRecyclerViewMemoAdapter(requireContext(), memoArrayList);
        adapter.setClickListener(this);
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshMemos(); // 앱이 포커스를 얻을 때 항상 최신화
    }

    private void loadMemosFromDB() {
        if (book == null || dbHelper == null || format == null) return;

        bookStateSave = dbHelper.getBookState(book.getId(), format);
        TimerAndMemoRecord record = bookStateSave.getDailyRecords().get(format);

        memoArrayList.clear();
        if (record != null) {
            memoArrayList.addAll(record.getMemos());
        }
    }

    private void refreshMemos() {
        loadMemosFromDB();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onMemoClick(View view, int position) {
        Memo memo = memoArrayList.get(position);
        Intent intent = new Intent(requireContext(), MemoWindows.class);
        intent.putExtra("mode", "edit");
        intent.putExtra("memoId", memo.getMemoId());
        intent.putExtra("page", memo.getPage());
        intent.putExtra("memo", memo.getMemo());
        intent.putExtra("index", position);
        getSubActivityResult.launch(intent);
    }

    @Override
    public void onMemoLongClick(View view, int position) {
        toggleDeleteMode();
    }

    private void toggleDeleteMode() {
        deleteMode = !deleteMode;
        adapter.setDeleteMode(deleteMode);
        adapter.notifyDataSetChanged();

        deleteBtn.setVisibility(deleteMode ? View.VISIBLE : View.GONE);
        Toast.makeText(requireContext(),
                deleteMode ? "삭제할 메모를 선택해주세요." : "메모 삭제 모드 종료",
                Toast.LENGTH_SHORT).show();
    }

    private void deleteSelectMemos() {
        ArrayList<Memo> removeMemoList = new ArrayList<>();
        for (Memo memo : memoArrayList) {
            if (memo.isSelected()) {
                removeMemoList.add(memo);
                dbHelper.deleteMemo(memo.getMemoId());
            }
        }

        memoArrayList.removeAll(removeMemoList);
        adapter.notifyDataSetChanged();
        Toast.makeText(requireContext(), "선택한 메모를 삭제하였습니다.", Toast.LENGTH_SHORT).show();

        toggleDeleteMode();
    }

    private final ActivityResultLauncher<Intent> getSubActivityResult = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    int memoId = result.getData().getIntExtra("memoId", -1);

                    String pageStr = result.getData().getStringExtra("page");
                    int resultPage = -1; // 기본값

                    if (pageStr != null && !pageStr.trim().isEmpty()) {
                        try {
                            resultPage = Integer.parseInt(pageStr);
                        } catch (NumberFormatException e) {
                            // 잘못된 숫자 입력 시 기본값(-1) 유지
                            e.printStackTrace();
                        }
                    }

                    String resultMemo = result.getData().getStringExtra("memo");
                    int index = result.getData().getIntExtra("index", -1);

                    if (index == -1) {
                        // 신규 추가
                        Memo memo = new Memo(resultPage, resultMemo);
                        memoArrayList.add(memo);
                        adapter.notifyItemInserted(memoArrayList.size() - 1);
                        dbHelper.addDailyMemoRecord(book.getId(), userId, format, resultPage, resultMemo);
                    } else {
                        // 기존 수정
                        Memo memo = memoArrayList.get(index);
                        memo.setPage(resultPage);
                        memo.setMemo(resultMemo);
                        dbHelper.updateMemo(memoId, resultPage, resultMemo);
                        adapter.notifyItemChanged(index);
                    }
                }
            }
    );
}
