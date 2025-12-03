package com.example.readingsupportapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookReview;
import com.example.readingsupportapp.structure.BookStateSave;
import com.example.readingsupportapp.structure.Memo;
import com.example.readingsupportapp.structure.TimerAndMemoRecord;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "reading_app.db";
    public static final int DATABASE_VERSION = 2;

    // ==================== USERS TABLE ====================
    public static final String TABLE_USERS = "users";
    public static final String USERS_COL_ID = "user_id";
    public static final String USERS_COL_PHONE = "phone";
    public static final String USERS_COL_PASSWORD = "password";

    // ==================== BOOKS TABLE ====================
    public static final String TABLE_BOOKS = "books";
    public static final String BOOKS_COL_ID = "book_id";
    public static final String BOOKS_COL_USER_ID_FK = "user_id_FK"; // FK
    public static final String BOOKS_COL_TITLE = "title";
    public static final String BOOKS_COL_AUTHOR = "author";
    public static final String BOOKS_COL_PUBLISHER = "publisher";
    public static final String BOOKS_COL_COVER = "cover_image";

    // ==================== MEMO TABLE ====================
    public static final String TABLE_MEMO = "daily_memo_records";
    public static final String MEMO_COL_ID = "memo_id";
    public static final String MEMO_COL_USER_ID_FK = "user_id_FK"; // FK
    public static final String MEMO_COL_BOOK_ID_FK = "book_id";    // FK
    public static final String MEMO_COL_DATE = "date";
    public static final String MEMO_COL_PAGE = "memoPage";
    public static final String MEMO_COL_TEXT = "memo";

    // ==================== TIMER TABLE ====================
    public static final String TABLE_TIMER = "daily_timer_records";
    public static final String TIMER_COL_ID = "timer_id";
    public static final String TIMER_COL_USER_ID_FK = "user_id_FK"; // FK
    public static final String TIMER_COL_BOOK_ID_FK = "book_id";    // FK
    public static final String TIMER_COL_DATE = "date";
    public static final String TIMER_COL_SECONDS = "timer_seconds";

    // ==================== Rating Table ===================
    public static final String TABLE_RATING = "book_rating";
    public static final String RATING_COL_ID = "rating_id";
    public static final String RATING_COL_USER_ID_FK = "user_id_FK";
    public static final String RATING_COL_BOOK_ID_FK = "book_id";
    public static final String RATING_COL_SCORE = "book_score";
    public static final String RATING_COL_BEFORE_READING = "before_reading";
    public static final String RATING_COL_AFTER_READING = "after_reading";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 사용자 정보 테이블
        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + " (" +
                        USERS_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        USERS_COL_PHONE + " TEXT UNIQUE, " +
                        USERS_COL_PASSWORD + " TEXT" +
                        ");"
        );

        // 책 테이블
        db.execSQL(
                "CREATE TABLE " + TABLE_BOOKS + " (" +
                        BOOKS_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        BOOKS_COL_USER_ID_FK + " INTEGER, " +
                        BOOKS_COL_TITLE + " TEXT, " +
                        BOOKS_COL_AUTHOR + " TEXT, " +
                        BOOKS_COL_PUBLISHER + " TEXT, " +
                        BOOKS_COL_COVER + " TEXT, " +
                        "FOREIGN KEY(" + BOOKS_COL_USER_ID_FK + ") REFERENCES " +
                        TABLE_USERS + "(" + USERS_COL_ID + ")" +
                        ");"
        );

        // 유저-책-날짜별 메모 기록 테이블
        db.execSQL(
                "CREATE TABLE " + TABLE_MEMO + " (" +
                        MEMO_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        MEMO_COL_USER_ID_FK + " INTEGER, " +
                        MEMO_COL_BOOK_ID_FK + " INTEGER, " +
                        MEMO_COL_DATE + " TEXT, " +
                        MEMO_COL_PAGE + " INTEGER, " +
                        MEMO_COL_TEXT + " TEXT, " +
                        "FOREIGN KEY(" + MEMO_COL_USER_ID_FK + ") REFERENCES users(user_id), " +
                        "FOREIGN KEY(" + MEMO_COL_BOOK_ID_FK + ") REFERENCES books(book_id)" +
                        ");"
        );

        // 유저-책-날짜별 타이머 기록 테이블
        db.execSQL(
                "CREATE TABLE " + TABLE_TIMER + " (" +
                        TIMER_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        TIMER_COL_USER_ID_FK + " INTEGER, " +
                        TIMER_COL_BOOK_ID_FK + " INTEGER, " +
                        TIMER_COL_DATE + " TEXT, " +
                        TIMER_COL_SECONDS + " INTEGER, " +
                        "FOREIGN KEY(" + TIMER_COL_USER_ID_FK + ") REFERENCES users(user_id), " +
                        "FOREIGN KEY(" + TIMER_COL_BOOK_ID_FK + ") REFERENCES books(book_id)" +
                        ");"
        );

        // 유저-책-독서 감상 기록 테이블
        db.execSQL(
                "CREATE TABLE " + TABLE_RATING + " (" +
                        RATING_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        RATING_COL_USER_ID_FK + " INTEGER, " +
                        RATING_COL_BOOK_ID_FK + " INTEGER, " +
                        RATING_COL_SCORE + " FLOAT, " +
                        RATING_COL_BEFORE_READING + " TEXT, " +
                        RATING_COL_AFTER_READING + " TEXT, " +
                        "FOREIGN KEY(" + RATING_COL_USER_ID_FK + ") REFERENCES users(user_id), " +
                        "FOREIGN KEY(" + RATING_COL_BOOK_ID_FK + ") REFERENCES books(book_id)" +
                        ");"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TIMER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // 사용자 회원가입
    public long insertUser(String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(USERS_COL_PHONE, phone);
        cv.put(USERS_COL_PASSWORD, password);
        return db.insert(TABLE_USERS, null, cv);
    }

    // 로그인
    public int loginUser(String phone, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + USERS_COL_ID + " FROM " + TABLE_USERS +
                " WHERE " + USERS_COL_PHONE + "=? AND " + USERS_COL_PASSWORD + "=?",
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
        Cursor c = db.rawQuery("SELECT 1 FROM " + TABLE_USERS + " WHERE " + USERS_COL_PHONE +
                "=?", new String[]{phone});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    // 책 삽입
    public long insertBook(Book book, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(BOOKS_COL_USER_ID_FK, userId);
        cv.put(BOOKS_COL_TITLE, book.getTitle());
        cv.put(BOOKS_COL_AUTHOR, book.getAuthor());
        cv.put(BOOKS_COL_PUBLISHER, book.getPublisher());
        return db.insert(TABLE_BOOKS, null, cv);
    }

    // 모든 책 가져오기
    public ArrayList<Book> getAllBooks(int userId) {
        ArrayList<Book> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_BOOKS +
                " WHERE " + BOOKS_COL_USER_ID_FK + "=?", new String[]{String.valueOf(userId)});

        if (c.moveToFirst()) {
            do {
                int id = c.getInt(c.getColumnIndexOrThrow(BOOKS_COL_ID ));
                String title = c.getString(c.getColumnIndexOrThrow(BOOKS_COL_TITLE));
                String author = c.getString(c.getColumnIndexOrThrow(BOOKS_COL_AUTHOR));
                String publisher = c.getString(c.getColumnIndexOrThrow(BOOKS_COL_PUBLISHER));
                list.add(new Book(id, title, author, publisher));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // 책 삭제
    public void deleteBook(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BOOKS, BOOKS_COL_ID + "=?", new String[]{Integer.toString(id)});
    }

    // 책 정보 업데이트
    public void updateBook(int bookId, String title, String author, String publisher) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(BOOKS_COL_TITLE, title);
        cv.put(BOOKS_COL_AUTHOR, author);
        cv.put(BOOKS_COL_PUBLISHER, publisher);

        db.update(TABLE_BOOKS, cv, BOOKS_COL_ID + "=?", new String[]{String.valueOf(bookId)});
    }
    public Book getBookInfo(int bookId) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BOOKS +
                        " WHERE " + BOOKS_COL_ID + "=?",
                new String[]{String.valueOf(bookId)}
        );

        if (cursor.moveToFirst()) {
            Book book = new Book(
                    cursor.getInt(cursor.getColumnIndexOrThrow(BOOKS_COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(BOOKS_COL_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(BOOKS_COL_AUTHOR)),
                    cursor.getString(cursor.getColumnIndexOrThrow(BOOKS_COL_PUBLISHER))
            );
            cursor.close();
            return book;
        }
        cursor.close();
        return null;
    }

    // timer 기록 추가
    public void addDailyTimerRecord(int bookId, int userId, String date, String timer) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(TIMER_COL_USER_ID_FK, userId);
        cv.put(TIMER_COL_BOOK_ID_FK, bookId);
        cv.put(TIMER_COL_DATE, date);
        cv.put(TIMER_COL_SECONDS, Integer.parseInt(timer)); // 필요 시 변환

        db.insert(TABLE_TIMER, null, cv);
    }

    // memo 기록 추가
    public void addDailyMemoRecord(int bookId, int userId, String date, int memoPage, String memo) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(MEMO_COL_USER_ID_FK, userId);
        cv.put(MEMO_COL_BOOK_ID_FK, bookId);
        cv.put(MEMO_COL_DATE, date);
        cv.put(MEMO_COL_PAGE, memoPage);
        cv.put(MEMO_COL_TEXT, memo); // 필요 시 변환

        db.insert(TABLE_MEMO, null, cv);
    }
    
    // 메모 삭제
    public void deleteMemo(int memoId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MEMO, MEMO_COL_ID + "=?", new String[]{Integer.toString(memoId)});
    }

    // 메모 정보 업데이트
    public void updateMemo(int memoId, int memoPage, String memo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(MEMO_COL_PAGE, memoPage);
        cv.put(MEMO_COL_TEXT, memo);

        db.update(TABLE_MEMO, cv, MEMO_COL_ID + "=?", new String[]{String.valueOf(memoId)});
    }

    public BookStateSave getBookState(int bookId, String date) {
        SQLiteDatabase db = this.getReadableDatabase();

        BookStateSave state = new BookStateSave();
        TimerAndMemoRecord record = new TimerAndMemoRecord();

        // 1) 메모들 가져오기
        Cursor memoCursor = db.query(
                TABLE_MEMO,
                new String[]{MEMO_COL_ID, MEMO_COL_PAGE, MEMO_COL_TEXT},
                MEMO_COL_BOOK_ID_FK + "=? AND " + MEMO_COL_DATE + "=?",
                new String[]{String.valueOf(bookId), date},
                null, null, null
        );

        while (memoCursor.moveToNext()) {
            int memoId = memoCursor.getInt(memoCursor.getColumnIndexOrThrow(MEMO_COL_ID));
            int page = memoCursor.getInt(memoCursor.getColumnIndexOrThrow(MEMO_COL_PAGE));
            String memoText = memoCursor.getString(memoCursor.getColumnIndexOrThrow(MEMO_COL_TEXT));

            record.addMemo(new Memo(memoId, page, memoText));
        }
        memoCursor.close();

        // 2) 타이머들 가져오기
        Cursor timerCursor = db.query(
                TABLE_TIMER,
                new String[]{TIMER_COL_SECONDS},
                TIMER_COL_BOOK_ID_FK + "=? AND " + TIMER_COL_DATE + "=?",
                new String[]{String.valueOf(bookId), date},
                null, null, null
        );

        while (timerCursor.moveToNext()) {
            record.addSession(String.valueOf(
                    timerCursor.getInt(timerCursor.getColumnIndexOrThrow(TIMER_COL_SECONDS))
            ));
        }
        timerCursor.close();

        // BookStateSave 객체에 저장
        state.setDailyRecords(date, record);
        return state;
    }

    // 책-rating 기록 추가
    public void setBooksRating(int userId, int bookId, String beforeReading) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(RATING_COL_USER_ID_FK, userId);
        cv.put(RATING_COL_BOOK_ID_FK, bookId);
        cv.put(RATING_COL_SCORE, 0);
        cv.put(RATING_COL_BEFORE_READING, beforeReading);
        cv.put(RATING_COL_AFTER_READING, "");

        db.insert(TABLE_RATING, null, cv);
    }

    // 책-rating 기록 가져오기
    public BookReview getBooksRating(int userId, int bookId) {
        SQLiteDatabase db = this.getReadableDatabase();
        BookReview bookReview = null;

        Cursor ratingCursor = db.query(
                TABLE_RATING,
                new String[]{RATING_COL_ID, RATING_COL_BOOK_ID_FK, RATING_COL_SCORE, RATING_COL_BEFORE_READING, RATING_COL_AFTER_READING},
                RATING_COL_USER_ID_FK + "=? AND " + RATING_COL_BOOK_ID_FK + "=?",
                new String[]{String.valueOf(userId), String.valueOf(bookId)},
                null, null, null
        );

        if (ratingCursor == null) return null;

        try {
            if (ratingCursor.moveToFirst()) {
                // 한 행만 있으면 충분하므로 do-while가 아닌 첫 행만 읽어도 됨
                int ratingId = ratingCursor.getInt(ratingCursor.getColumnIndexOrThrow(RATING_COL_ID));
                int bId = ratingCursor.getInt(ratingCursor.getColumnIndexOrThrow(RATING_COL_BOOK_ID_FK));
                float score = ratingCursor.getFloat(ratingCursor.getColumnIndexOrThrow(RATING_COL_SCORE));

                String before = ratingCursor.getString(ratingCursor.getColumnIndexOrThrow(RATING_COL_BEFORE_READING));
                String after  = ratingCursor.getString(ratingCursor.getColumnIndexOrThrow(RATING_COL_AFTER_READING));

                if (before == null) before = "";
                if (after == null) after = "";

                bookReview = new BookReview();
                bookReview.setRatingId(ratingId);
                bookReview.setBookId(bId);
                bookReview.setRatingScore(score);
                bookReview.setBeforeReading(before);
                bookReview.setAfterReading(after);
            }
        } finally {
            ratingCursor.close();
        }

        return bookReview;
    }


    public void updateBookRating(int ratingId, float ratingScore, String afterReading) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(RATING_COL_SCORE, ratingScore);
        cv.put(RATING_COL_AFTER_READING, afterReading);

        db.update(TABLE_RATING, cv, RATING_COL_ID + "=?", new String[]{String.valueOf(ratingId)});
    }
}
