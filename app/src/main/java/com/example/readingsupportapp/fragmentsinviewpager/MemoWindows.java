package com.example.readingsupportapp.fragmentsinviewpager;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.readingsupportapp.R;

public class MemoWindows extends AppCompatActivity {
    private EditText pageEditText, memoEditText;
    private Button saveBtn, cancelBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memo_windows);

        pageEditText = (EditText) findViewById(R.id.pageEditText);
        memoEditText = (EditText) findViewById(R.id.memoEditText);
        memoEditText.setMovementMethod(new ScrollingMovementMethod());
        saveBtn = (Button) findViewById(R.id.saveBtn);
        cancelBtn = (Button) findViewById(R.id.cancelBtn);

        Intent intent = getIntent();
        String mode = intent.getStringExtra("mode");
        if ("edit".equals(mode)) {
            int page = intent.getIntExtra("page", -1);
            String memo = intent.getStringExtra("memo");

            if (page != -1) {
                pageEditText.setText(String.valueOf(page));
            }

            if (memo != null) {
                memoEditText.setText(memo);
            }
        }

        saveBtn.setOnClickListener(v -> {
            // 아무것도 입력안하면? => 그냥 취소 됨.
            String pageStr = pageEditText.getText().toString().trim();
            if (pageStr.isEmpty()) {
                setResult(RESULT_CANCELED);
                finish();
                return;
            }
            Intent resultIntent = new Intent();
            int index = getIntent().getIntExtra("index", -1);
            int memoId = getIntent().getIntExtra("memoId", -1);

            resultIntent.putExtra("memoId", memoId);
            resultIntent.putExtra("index", index);
            resultIntent.putExtra("page", pageEditText.getText().toString());
            resultIntent.putExtra("memo", memoEditText.getText().toString());
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        cancelBtn.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}