package com.example.gradechecker;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.content.Intent;
import java.util.ArrayList;
import android.widget.LinearLayout;
import android.util.TypedValue;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MainActivity extends AppCompatActivity {

    private ArrayList<String> history = new ArrayList<>();
    private LinearLayout historyBox;
    private static final String TAG = "GradeChecker";
    private EditText etMark;
    private TextView tvGrade;
    private static final String KEY_GRADE = "grade";

    private static final String KEY_HISTORY = "history";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        etMark = findViewById(R.id.etMark);
        tvGrade = findViewById(R.id.tvGrade);
        historyBox = findViewById(R.id.historyBox);

        if (savedInstanceState != null) {
            tvGrade.setText(
                    savedInstanceState.getString(KEY_GRADE, ""));
            historyBox = findViewById(R.id.historyBox);

            if (savedInstanceState != null) {
                tvGrade.setText(
                        savedInstanceState.getString(KEY_GRADE, ""));

                ArrayList<String> saved =
                        savedInstanceState.getStringArrayList(KEY_HISTORY);
                if (saved != null) {
                    history = saved;
                    for (String line : history) addHistoryRow(line);
                }
            }
        }
        Button btnCheck = findViewById(R.id.btnCheck);

        btnCheck.setOnClickListener(v -> {
            String input = etMark.getText().toString().trim();
            if (input.isEmpty()) {
                etMark.setError("Please enter a mark");
                return;
            }

            int mark = Integer.parseInt(input);
            Log.d(TAG, "mark = " + mark);
            tvGrade.setText("Grade: " + toGrade(mark));


            AlertDialog wait = new MaterialAlertDialogBuilder(this)
                    .setView(R.layout.dialog_wait)
                    .setCancelable(false).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                wait.dismiss();   // when the work ends
                String grade = toGrade(mark);
                Intent intent = new Intent(MainActivity.this,
                        ResultActivity.class);
                intent.putExtra(ResultActivity.EXTRA_MARK, mark);
                intent.putExtra(ResultActivity.EXTRA_GRADE, grade);
                String line = mark + " -> " + grade;
                history.add(line);
                addHistoryRow(line);
                startActivity(intent);
            }, 1500);            // 1.5 seconds


        });

        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Clear the mark?")
                        .setMessage("The box will be emptied.")
                        .setPositiveButton("Clear", (d, w) -> {
                            etMark.setText("");
                            tvGrade.setText("");
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        Log.d(TAG, "Main onCreate");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_GRADE, tvGrade.getText().toString());
        outState.putStringArrayList(KEY_HISTORY, history);
    }

    private void addHistoryRow(String line) {
        TextView tv = new TextView(this);
        tv.setText(line);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setPadding(dp(4), 0, dp(4), 0);
        historyBox.addView(tv, 0);   // newest on top
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }

    @Override protected void onStart() {
        super.onStart();
        Log.d(TAG, "Main onStart");
    }
    @Override protected void onResume() {
        super.onResume();
        Log.d(TAG, "Main onResume");
    }
    @Override protected void onPause() {
        super.onPause();
        Log.d(TAG, "Main onPause");
    }
    @Override protected void onStop() {
        super.onStop();
        Log.d(TAG, "Main onStop");
    }
    @Override protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Main onDestroy");
    }

    private String toGrade(int mark) {
        if (mark >= 80)
            return "A";
        else if (mark >= 65)
            return "B";
        else if (mark >= 50)
            return "C";
        else if (mark >= 40)
            return "D";
        else return "F (fail)";
    }
}