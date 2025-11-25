package com.example.readingsupportapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.readingsupportapp.R;
import com.example.readingsupportapp.structure.Memo;

import java.util.ArrayList;

public class MyRecyclerViewMemoAdapter extends RecyclerView.Adapter<MyRecyclerViewMemoAdapter.MemoViewHolder> {
    private ArrayList<Memo> memos;
    private LayoutInflater mInflater;
    private ItemClickListener mClickListener;
    private boolean deleteMode = false;

    public MyRecyclerViewMemoAdapter(Context context, ArrayList<Memo> memos) {
        this.mInflater = LayoutInflater.from(context);
        this.memos = memos;
    }

    @NonNull
    @Override
    public MemoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.memo_item, parent, false);
        return new MemoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyRecyclerViewMemoAdapter.MemoViewHolder holder, int position) {
        Memo memo = memos.get(position);

        holder.memoPage.setText(String.valueOf(memo.getPage()));

        holder.checkBoxDelete.setOnCheckedChangeListener(null);
        holder.checkBoxDelete.setChecked(memo.isSelected());
        holder.checkBoxDelete.setVisibility(deleteMode ? View.VISIBLE : View.GONE);

        holder.checkBoxDelete.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                memos.get(pos).setSelected(isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return memos.size();
    }

    public class MemoViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        TextView memoPage;
        CheckBox checkBoxDelete;

        MemoViewHolder(View itemView) {
            super(itemView);

            memoPage = itemView.findViewById(R.id.memoPage);
            checkBoxDelete = itemView.findViewById(R.id.checkDelete);

            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (!deleteMode && mClickListener != null) mClickListener.onMemoClick(view, getAdapterPosition());
        }

        @Override
        public boolean onLongClick(View view) {
            if (!deleteMode && mClickListener != null) mClickListener.onMemoLongClick(view, getAdapterPosition());
            return true;
        }


    }

    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    public interface ItemClickListener {
        void onMemoClick(View view, int position);
        void onMemoLongClick(View view, int position);
    }

    public void setDeleteMode(boolean mode) {
        deleteMode = mode;
    }
}