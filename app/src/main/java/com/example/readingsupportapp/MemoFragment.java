package com.example.readingsupportapp;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

    public MemoFragment() {
        // Required empty public constructor
    }

    public static MemoFragment newInstance(BookStateSave bookStateSave) {
        MemoFragment fragment = new MemoFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("bookStateSave", bookStateSave);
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
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_memo, container, false);
        recyclerView = view.findViewById(R.id.recylerViewMemo);
        floatingActionButton = view.findViewById(R.id.floatingActionButton);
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

    }

    @Override
    public void onMemoLongClick(View view, int position) {

    }

    private final ActivityResultLauncher<Intent> getSubActivityResult = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    int resultPage = Integer.parseInt(result.getData().getStringExtra("page"));
                    String resultMemo = result.getData().getStringExtra("memo");
                    Memo memo = new Memo(resultPage, resultMemo);
                    memoArrayList.add(memo);
                    adapter.notifyItemInserted(memoArrayList.size() - 1);
                }
            }
    );
}