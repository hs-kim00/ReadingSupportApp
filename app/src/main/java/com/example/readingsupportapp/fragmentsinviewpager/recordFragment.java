package com.example.readingsupportapp.fragmentsinviewpager;

import android.app.DatePickerDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.ListView;
import android.widget.TextView;

import com.example.readingsupportapp.DBHelper;
import com.example.readingsupportapp.R;
import com.example.readingsupportapp.structure.Book;
import com.example.readingsupportapp.structure.BookStateSave;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class recordFragment extends Fragment {
    private DatePickerDialog datePickerDialog;
    private TextView dateText, averageTime;
    private String format;
    private int userId, bookId;
    private DBHelper dbHelper;
    private List<String> timerRecord = new ArrayList<>();
    private ListView stopwatchList;
    ArrayAdapter<String> adapter;
    List<Integer> timerRecordSecond = new ArrayList<>();

    public recordFragment() {
        // Required empty public constructor
    }

    @Override
    public void onResume() {
        super.onResume();
        BookStateSave bookStateSave = dbHelper.getBookState(bookId, format);
        timerRecord.clear();
        timerRecordSecond.clear();
        List<String> timerRecordTemp = bookStateSave.getDailyRecords().get(format).getReadingSessions();
        for (String timer : timerRecordTemp) {
            int stopwatchInt = Integer.valueOf(timer);
            timerRecord.add(secondsToTime(stopwatchInt));
            timerRecordSecond.add(stopwatchInt);
        }
        updateAverageTime(timerRecordSecond);
        adapter.notifyDataSetChanged();
    }

    public static recordFragment newInstance(int userId, Book book, String format) {
        recordFragment fragment = new recordFragment();
        Bundle args = new Bundle();
        args.putInt("userId", userId);
        args.putInt("bookId", book.getId());
        args.putString("format", format);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new DBHelper(getContext());

        if (getArguments() != null) {
            userId = (int) getArguments().getInt("userId", -1);
            bookId = (int) getArguments().getInt("bookId");
            format = (String) getArguments().getString("format");

            BookStateSave bookStateSave = dbHelper.getBookState(bookId, format);
            List<String> timerRecordTemp = bookStateSave.getDailyRecords().get(format).getReadingSessions();
            for (String timer : timerRecordTemp) {
                int stopwatchInt = Integer.valueOf(timer);
                timerRecord.add(secondsToTime(stopwatchInt));
                timerRecordSecond.add(stopwatchInt);
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_stopwatch_record, container, false);
        dateText = view.findViewById(R.id.date);
        dateText.setText(format);
        dateText.setOnClickListener(datePickerClick);

        stopwatchList = (ListView) view.findViewById(R.id.stopwatchList);
        adapter = new ArrayAdapter<String>(requireContext(),
                android.R.layout.simple_list_item_1, timerRecord);
        stopwatchList.setAdapter(adapter);

        averageTime = view.findViewById(R.id.averageTime);
        updateAverageTime(timerRecordSecond);
        return view;
    }
    private View.OnClickListener datePickerClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            final Calendar c = Calendar.getInstance();
            int mYear = c.get(Calendar.YEAR);
            int mMonth = c.get(Calendar.MONTH);
            int mDay = c.get(Calendar.DAY_OF_MONTH);

            datePickerDialog = new DatePickerDialog(requireContext(), new DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(DatePicker datePicker, int year, int monthOfYear, int dayOfMonth) {
                    format = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
                    dateText.setText(format);
                    timerRecord.clear();
                    BookStateSave bookStateSave = dbHelper.getBookState(bookId, format);
                    List<String> timerRecordTemp = bookStateSave.getDailyRecords().get(format).getReadingSessions();
                    timerRecordSecond.clear();
                    for (String timer : timerRecordTemp) {
                        int sec = Integer.valueOf(timer);
                        timerRecord.add(secondsToTime(sec));
                        timerRecordSecond.add(sec);
                    }
                    updateAverageTime(timerRecordSecond);
                    adapter.notifyDataSetChanged();
                }
            }, mYear, mMonth, mDay);
            datePickerDialog.show();
        }
    };

    private String secondsToTime(int time) {
        int h = time / 3600;
        int m = (time % 3600)/ 60;
        int s = time % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    private void updateAverageTime(List<Integer> timerRecordSecond) {
        if (timerRecordSecond.isEmpty()) {
            averageTime.setText("하루 평균 독서시간 : 00:00:00");
            return;
        }

        int sum = 0;
        for (int sec : timerRecordSecond) sum += sec;

        int avg = sum / timerRecordSecond.size();

        averageTime.setText("하루 평균 독서시간 : " + secondsToTime(avg));
    }
}