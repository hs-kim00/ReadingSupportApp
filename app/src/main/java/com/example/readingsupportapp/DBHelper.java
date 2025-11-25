package com.example.readingsupportapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookStateSave;
import com.example.readingsupportapp.structure.TimerAndMemoRecord;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "reading_app.db";
    public static final int DATABASE_VERSION = 1;

    // userTable
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_PHONE_NUM = "phone";
    public static final String COL_PASSWORD = "password";

    // bookTable
    public static final String TABLE_BOOKS = "books";
    public static final String COL_BOOK_ID = "book_id";
    public static final String COL_USER_ID_FK = "user_id_FK";  // FK
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_PUBLISHER = "publisher";
    public static final String COL_COVER = "cover_image";

    // recordTable
    public static final String TABLE_DAILY = "daily_records";
    public static final String COL_DAILY_ID = "id";
    public static final String COL_DATE = "date";
    public static final String COL_MEMO = "memo";
    public static final String COL_TIMER = "timer_seconds";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 사용자 정보 테이블
        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + " (" +
                        COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_PHONE_NUM + " TEXT UNIQUE, " +
                        COL_PASSWORD + " TEXT" +
                        ");"
        );

        // 책 테이블
        db.execSQL(
                "CREATE TABLE " + TABLE_BOOKS + " (" +
                        COL_BOOK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_USER_ID_FK + " INTEGER, " +
                        COL_TITLE + " TEXT, " +
                        COL_AUTHOR + " TEXT, " +
                        COL_PUBLISHER + " TEXT, " +
                        COL_COVER + " TEXT, " +
                        "FOREIGN KEY(" + COL_USER_ID_FK + ") REFERENCES " +
                        TABLE_USERS + "(" + COL_USER_ID + ")" +
                        ");"
        );

        // 날짜별 기록 테이블
        db.execSQL(
                "CREATE TABLE " + TABLE_DAILY + " (" +
                        COL_DAILY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_USER_ID_FK + " INTEGER, " +
                        COL_BOOK_ID + " INTEGER, " +
                        COL_DATE + " TEXT, " +
                        COL_MEMO + " TEXT, " +
                        COL_TIMER + " INTEGER, " +
                        "FOREIGN KEY(" + COL_USER_ID_FK + ") REFERENCES users(user_id), " +
                        "FOREIGN KEY(" + COL_BOOK_ID + ") REFERENCES books(book_id)" +
                        ");"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DAILY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // 사용자 회원가입
    public long insertUser(String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PHONE_NUM, phone);
        cv.put(COL_PASSWORD, password);
        return db.insert(TABLE_USERS, null, cv);
    }

    // 로그인
    public int loginUser(String phone, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_USER_ID + " FROM " + TABLE_USERS +
                " WHERE " + COL_PHONE_NUM + "=? AND " + COL_PASSWORD + "=?",
                new String[]{phone, password});

        if (c.moveToFirst()) {
            int uid = c.getInt(0);
            c.close();
            return uid;
        }
        c.close();
        return -1;
    }

    // 사용자 회원 여부 확인
    public boolean isPhoneExists(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT 1 FROM " + TABLE_USERS + " WHERE " + COL_PHONE_NUM +
                "=?", new String[]{phone});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    // 책 삽입
    public long insertBook(Book book, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_ID_FK, userId);
        cv.put(COL_TITLE, book.getTitle());
        cv.put(COL_AUTHOR, book.getAuthor());
        cv.put(COL_PUBLISHER, book.getPublisher());
        return db.insert(TABLE_BOOKS, null, cv);
    }

    // 모든 책 가져오기
    public ArrayList<Book> getAllBooks(int userId) {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_BOOKS +
                " WHERE " + COL_USER_ID_FK + "=?", new String[]{String.valueOf(userId)});

        if (c.moveToFirst()) {
            do {
                int id = c.getInt(c.getColumnIndexOrThrow(COL_BOOK_ID));
                String title = c.getString(c.getColumnIndexOrThrow(COL_TITLE));
                String author = c.getString(c.getColumnIndexOrThrow(COL_AUTHOR));
                String publisher = c.getString(c.getColumnIndexOrThrow(COL_PUBLISHER));
                list.add(new Book(id, title, author, publisher));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // 책 삭제
    public void deleteBook(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BOOKS, COL_BOOK_ID + "=?", new String[]{Integer.toString(id)});
    }

    // 책 정보 업데이트
    public void updateBook(int bookId, String title, String author, String publisher) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, title);
        cv.put(COL_AUTHOR, author);
        cv.put(COL_PUBLISHER, publisher);

        db.update(TABLE_BOOKS, cv, COL_BOOK_ID + "=?", new String[]{String.valueOf(bookId)});
    }

    public void addDailyTimerRecord(int bookId, String date, String timer) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_BOOK_ID, bookId);
        cv.put(COL_DATE, date);
        cv.put(COL_TIMER, Integer.parseInt(timer.replace(":", ""))); // 필요 시 변환

        db.insert(TABLE_DAILY, null, cv);
    }

    // 날짜별 기록 조회
    public BookStateSave getBookState(int bookId, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(
                TABLE_DAILY,
                new String[]{COL_MEMO, COL_TIMER},
                COL_BOOK_ID + "=? AND " + COL_DATE + "=?",
                new String[]{String.valueOf(bookId), date},
                null, null, null
        );

        BookStateSave state = new BookStateSave();

        if (c.moveToFirst()) {
            TimerAndMemoRecord record = new TimerAndMemoRecord();
            record.addMemo(c.getString(c.getColumnIndexOrThrow(COL_MEMO)));
            record.addSession(String.valueOf(c.getInt(c.getColumnIndexOrThrow(COL_TIMER))));
            state.setDailyRecords(date, record);
        }
        c.close();
        return state;
    }
}
