package com.example.readingsupportapp;

import android.widget.EditText;
import android.widget.ImageView;

import java.io.Serializable;

public class BookStateSave implements Serializable {
    private ImageView bookImg;
    private EditText editTitle, editAuthor, editPublisher;
}
