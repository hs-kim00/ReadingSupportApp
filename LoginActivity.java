package com.example.readingsupportapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class LoginActivity extends AppCompatActivity {
    Button loginButton, registerButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_layout);
        loginButton = (Button) findViewById(R.id.loginbutton);
        registerButton = (Button) findViewById(R.id.registerButton);
    }

    public void loginOrRegister(View v){
        if (v == loginButton) {
            Intent intent = new Intent(LoginActivity.this, MainBookSelect.class);
            startActivity(intent);
            finish();
        }
        else if (v == registerButton) {

        }
    }
}