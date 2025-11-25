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
    private int selectedIndex = -1;
    private FloatingActionButton floatingActionButton;
    static final int GET_STRING = 1;
    private Button deleteBtn;
    private BookStateSave bookStateSave;
    private TimerAndMemoRecord timerAndMemoRecord;
    private String format;

    public MemoFragment() {
        // Required empty public constructor
    }

    public static MemoFragment newInstance(int userId, Book book, BookStateSave bookStateSave, String format) {
        MemoFragment fragment = new MemoFragment();
        fragment.bookStateSave = bookStateSave;  // 참조 전달
        fragment.format = format;
        fragment.timerAndMemoRecord = bookStateSave.getDailyRecords().get(format);
        if (fragment.timerAndMemoRecord == null) {
            fragment.timerAndMemoRecord = new TimerAndMemoRecord();
            bookStateSave.setDailyRecords(format, fragment.timerAndMemoRecord);
        }
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_memo, container, false);

        recyclerView = view.findViewById(R.id.recylerViewMemo);
        floatingActionButton = view.findViewById(R.id.floatingActionButton);
        deleteBtn = view.findViewById(R.id.deleteBtn);

        deleteBtn.setOnClickListener(v -> {
            deleteSelectMemos();
        });
        floatingActionButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), MemoWindows.class);
            getSubActivityResult.launch(intent);
        });

        int columns = 3;
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), columns));

        adapter = new MyRecyclerViewMemoAdapter(requireContext(), memoArrayList);
        adapter.setClickListener(this);
        recyclerView.setAdapter(adapter);

        return view;
    }


    @Override
    public void onMemoClick(View view, int position) {
        Memo memo = memoArrayList.get(position);

        Intent intent = new Intent(requireContext(), MemoWindows.class);
        intent.putExtra("mode", "edit");   // 수정 모드
        intent.putExtra("page", memo.getPage());
        intent.putExtra("memo", memo.getMemo());
        intent.putExtra("index", position); // 어떤 메모인지 구분
        getSubActivityResult.launch(intent);
    }

    @Override
    public void onMemoLongClick(View view, int position) {
        toggleDeleteMode();
    }

    public void toggleDeleteMode() {
        deleteMode = !deleteMode;

        adapter.setDeleteMode(deleteMode);
        adapter.notifyDataSetChanged();

        if (deleteMode) {
            deleteBtn.setVisibility(View.VISIBLE);
            Toast.makeText(requireContext(), "삭제할 메모를 선택해주세요.", Toast.LENGTH_SHORT).show();
        }
        else {
            deleteBtn.setVisibility(View.GONE);
            Toast.makeText(requireContext(), "메모 삭제 모드 종료", Toast.LENGTH_SHORT).show();
        }
    }

    public void deleteSelectMemos() {
        ArrayList<Memo> removeMemoList = new ArrayList<>();
        for (Memo memo : memoArrayList) {
            if (memo.isSelected()) {
                removeMemoList.add(memo);
            }
        }

        memoArrayList.removeAll(removeMemoList);
        adapter.notifyDataSetChanged();

        Toast.makeText(requireContext(), "선택한 책을 삭제하였습니다.", Toast.LENGTH_SHORT).show();

        toggleDeleteMode();
    }

    private final ActivityResultLauncher<Intent> getSubActivityResult = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    int resultPage = Integer.parseInt(result.getData().getStringExtra("page"));
                    String resultMemo = result.getData().getStringExtra("memo");
                    int index = result.getData().getIntExtra("index", -1);

                    if (index == -1) {
                        // 신규 추가
                        Memo memo = new Memo(resultPage, resultMemo);
                        memoArrayList.add(memo);
                        adapter.notifyItemInserted(memoArrayList.size() - 1);
                    } else {
                        // 기존 수정
                        Memo memo = memoArrayList.get(index);
                        memo.setPage(resultPage);
                        memo.setMemo(resultMemo);
                        adapter.notifyItemChanged(index);
                    }

                    timerAndMemoRecord.addMemo(resultMemo);
                    bookStateSave.setRecordsModified(true);
                }
            }
    );
}