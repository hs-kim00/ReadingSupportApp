package com.example.readingsupportapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.readingsupportapp.maindisplay.MainActivity;

public class LoginActivity extends AppCompatActivity {
    DBHelper dbHelper;
    EditText phoneNum, password;
    Button loginButton, registerButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_layout);

        dbHelper = new DBHelper(this);
        phoneNum = (EditText) findViewById(R.id.phoneNumber);
        password = (EditText) findViewById(R.id.password);
        loginButton = (Button) findViewById(R.id.loginbutton);
        registerButton = (Button) findViewById(R.id.registerButton);
    }

    public void loginOrRegister(View v){
        if (v == loginButton) {
            String phoneNumStr = phoneNum.getText().toString();
            String passwordStr = password.getText().toString();
            int userId = dbHelper.loginUser(phoneNumStr, passwordStr);

            if (phoneNumStr.isEmpty() || passwordStr.isEmpty()) {
                Toast.makeText(this, "전화번호와 비밀번호를 입력하세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userId != -1) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("user_id", userId);
                startActivity(intent);
                finish();
            }
            else {
                Toast.makeText(this, "전화번호 또는 비밀번호가 틀립니다.", Toast.LENGTH_SHORT).show();
            }
        }
        else if (v == registerButton) {
            String phoneNumStr = phoneNum.getText().toString();
            String passwordStr = password.getText().toString();

            if (phoneNumStr.isEmpty() || passwordStr.isEmpty()) {
                Toast.makeText(this, "전화번호와 비밀번호를 입력하세요.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!dbHelper.isPhoneExists(phoneNumStr)) {
                dbHelper.insertUser(phoneNumStr, passwordStr);
                Toast.makeText(this, "회원가입 완료!", Toast.LENGTH_SHORT).show();
            }
            else {
                Toast.makeText(this, "이미 있는 폰 번호입니다.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}