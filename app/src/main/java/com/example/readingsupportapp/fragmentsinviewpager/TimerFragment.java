package com.example.readingsupportapp.fragmentsinviewpager;

import android.app.DatePickerDialog;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.readingsupportapp.DBHelper;
import com.example.readingsupportapp.R;
import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookStateSave;
import com.example.readingsupportapp.structure.TimerAndMemoRecord;

public class TimerFragment extends Fragment {
    private TextView timerText;
    private ImageView musicImg;
    private Button startBtn, saveBtn;
    boolean musicIsPlaying = false;
    private MediaPlayer mediaPlayer;
    private DatePickerDialog datePickerDialog;
    private String format;
    private BookStateSave bookStateSave;
    private TimerAndMemoRecord timerAndMemoRecord;
    public static final int INIT = 0, RUN = 1, PAUSE = 2;
    public static int STATUS = INIT;
    private long baseTime, pauseTime;
    private DBHelper dbHelper;
    private Book book;

    public TimerFragment() {
        // Required empty public constructor
    }


    // TODO: Rename and change types and number of parameters
    public static TimerFragment newInstance(int userId, Book book, BookStateSave bookStateSave, String format) {
        TimerFragment fragment = new TimerFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("book", book);
        bundle.putSerializable("bookStateSave", bookStateSave);
        bundle.putString("format", format);
        bundle.putInt("userId", userId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new DBHelper(getContext());

        if (getArguments() != null) {
            book = (Book) getArguments().getSerializable("book");
            bookStateSave = (BookStateSave) getArguments().getSerializable("bookStateSave");
            format = getArguments().getString("format");
            timerAndMemoRecord = bookStateSave.getDailyRecords().get(format);
            if (timerAndMemoRecord == null) {
                timerAndMemoRecord = new TimerAndMemoRecord();
                bookStateSave.setDailyRecords(format, timerAndMemoRecord);
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_timer, container, false);

        timerText = (TextView) view.findViewById(R.id.timerText);
        musicImg = (ImageView) view.findViewById(R.id.musicImg);
        startBtn = (Button) view.findViewById(R.id.stopwatchStart);
        saveBtn = (Button) view.findViewById(R.id.stopwatchRec);
        saveBtn.setEnabled(false);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupToggleMusic();

        startBtn.setOnClickListener(v -> {
            startButton();
        });

        saveBtn.setOnClickListener(v -> {
            recordButton();
        });
    }

    public void startButton() {
        switch (STATUS) {
            case INIT:
                baseTime = SystemClock.elapsedRealtime();

                handler.sendEmptyMessage(0);
                startBtn.setText("멈춤");

                STATUS = RUN;
                break;
            case RUN:
                handler.removeMessages(0);
                pauseTime = SystemClock.elapsedRealtime();

                startBtn.setText("시작");
                saveBtn.setEnabled(true);

                STATUS = PAUSE;
                break;
            case PAUSE:
                long reStart = SystemClock.elapsedRealtime();
                baseTime += (reStart - pauseTime);

                handler.sendEmptyMessage(0);
                startBtn.setText("멈춤");
                saveBtn.setEnabled(false);

                STATUS = RUN;
        }
    }

    private int timeStringToSeconds(String time) {
        String[] parts = time.split(":");
        int h = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        int s = Integer.parseInt(parts[2]);
        return h * 3600 + m * 60 + s;
    }

    private void recordButton() {
        timerAndMemoRecord.addSession(timerText.getText().toString());
        bookStateSave.setRecordsModified(true);

        dbHelper.addDailyTimerRecord(book.getId(), format,
                String.valueOf(timeStringToSeconds(timerText.getText().toString())));
        Toast.makeText(requireContext(), "기록이 저장되었습니다", Toast.LENGTH_SHORT).show();

        startBtn.setText("시작");
        saveBtn.setEnabled(false);

        timerText.setText("00:00:00");

        baseTime = 0;
        pauseTime = 0;
        STATUS = INIT;
    }

    private void setupToggleMusic() {
        musicImg.setOnClickListener(v -> {
            musicIsPlaying = !musicIsPlaying;

            if (musicIsPlaying) {
                musicImg.setImageResource(R.drawable.ic_baseline_music_note_24);
                if (mediaPlayer == null) {
                    mediaPlayer = MediaPlayer.create(requireContext(), R.raw.gymnopedies);
                    mediaPlayer.setLooping(true);
                }
                mediaPlayer.start();
            }
            else {
                musicImg.setImageResource(R.drawable.ic_baseline_music_off_24);
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private String getTime() {
        long nowTime = SystemClock.elapsedRealtime();
        long overTime = nowTime - baseTime;

        long h = overTime / 3600000;
        long m = (overTime % 3600000) / 60000;
        long s = (overTime % 60000) / 1000;

        String recTime = String.format("%02d:%02d:%02d", h, m, s);
        return recTime;
    }
    Handler handler = new Handler() {
        @Override
        public void handleMessage(@NonNull Message msg) {
            timerText.setText(getTime());
            handler.sendEmptyMessage(0);
        }
    };
}