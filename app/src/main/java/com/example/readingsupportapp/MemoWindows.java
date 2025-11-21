package com.example.readingsupportapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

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

        saveBtn.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.putExtra("page", pageEditText.getText().toString());
            intent.putExtra("memo", memoEditText.getText().toString());
            setResult(RESULT_OK, intent);
            finish();
        });

        cancelBtn.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}