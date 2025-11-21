package com.example.readingsupportapp;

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
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Calendar;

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

    public TimerFragment() {
        // Required empty public constructor
    }


    // TODO: Rename and change types and number of parameters
    public static TimerFragment newInstance(BookStateSave bookStateSave) {
        TimerFragment fragment = new TimerFragment();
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

        View view = inflater.inflate(R.layout.fragment_timer, container, false);

        timerText = (TextView) view.findViewById(R.id.timerText);
        musicImg = (ImageView) view.findViewById(R.id.musicImg);
        startBtn = (Button) view.findViewById(R.id.stopwatchStart);
        saveBtn = (Button) view.findViewById(R.id.stopwatchRec);
        saveBtn.setEnabled(false);

        timerAndMemoRecord = new TimerAndMemoRecord();
        bookStateSave = (BookStateSave) getArguments().getSerializable("bookStateSave");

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

    private void setupCalender() {
        final Calendar c = Calendar.getInstance();
        int mYear = c.get(Calendar.YEAR);
        int mMonth = c.get(Calendar.MONTH);
        int mDay = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker datePicker, int year, int month, int dayOfMonth) {
                        format = year + "-" + (month + 1) + "-" + dayOfMonth;
                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.show();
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

    private void recordButton() {
        timerAndMemoRecord.addSession(timerText.getText().toString());
        bookStateSave.setDailyRecords(format, timerAndMemoRecord);
        bookStateSave.setRecordsModified(true);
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