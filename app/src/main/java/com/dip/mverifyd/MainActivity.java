package com.dip.mverifyd;

import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    private RadioGroup radioGroupGoal;
    private RadioButton radioWakeUp, radioSleep;
    private Button btnPickTime, btnCalculate;
    private CardView inputCard, resultCard;
    private AppCompatButton btnCopy, btnShare, btnReset;
    private TextView selectedTime, textResult, textResultLabel;
    private LinearLayout actionButtons;

    private int pickedHour = -1, pickedMinute = -1;
    private boolean timePicked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        radioGroupGoal  = findViewById(R.id.radioGroupGoal);
        radioWakeUp     = findViewById(R.id.radioWakeUp);
        radioSleep      = findViewById(R.id.radioSleep);
        btnPickTime     = findViewById(R.id.btnPickTime);
        btnCalculate    = findViewById(R.id.btnCalculate);
        inputCard       = findViewById(R.id.inputCard);
        resultCard      = findViewById(R.id.resultCard);
        btnCopy         = findViewById(R.id.btnCopy);
        btnShare        = findViewById(R.id.btnShare);
        btnReset        = findViewById(R.id.btnReset);
        selectedTime    = findViewById(R.id.selectedTime);
        textResult      = findViewById(R.id.textResult);
        textResultLabel = findViewById(R.id.textResultLabel);
        actionButtons   = findViewById(R.id.actionButtons);

        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnPickTime.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            TimePickerDialog picker = new TimePickerDialog(
                    this,
                    (tp, hourOfDay, minute) -> {
                        pickedHour = hourOfDay;
                        pickedMinute = minute;
                        timePicked = true;
                        String ampm = (hourOfDay < 12) ? "AM" : "PM";
                        int displayHour = hourOfDay % 12;
                        if (displayHour == 0) displayHour = 12;
                        selectedTime.setText(String.format("%02d:%02d %s", displayHour, minute, ampm));
                    },
                    now.get(Calendar.HOUR_OF_DAY),
                    now.get(Calendar.MINUTE),
                    false
            );
            picker.show();
        });

        btnCalculate.setOnClickListener(v -> {
            if (!timePicked) {
                Toast.makeText(this, "Please pick a time.", Toast.LENGTH_SHORT).show();
                return;
            }
            int checkedId = radioGroupGoal.getCheckedRadioButtonId();
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, pickedHour);
            cal.set(Calendar.MINUTE, pickedMinute);
            cal.set(Calendar.SECOND, 0);
            Date selectedDate = cal.getTime();

            String result;
            if (checkedId == R.id.radioWakeUp) {
                result = getSleepTimes(selectedDate);
            } else if (checkedId == R.id.radioSleep) {
                result = getWakeUpTimes(selectedDate);
            } else {
                Toast.makeText(this, "Please select your goal.", Toast.LENGTH_SHORT).show();
                return;
            }
            textResult.setText(result);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        });

        btnCopy.setOnClickListener(v -> {
            String result = textResult.getText().toString();
            if (!result.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("SleepSync", result);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            String result = textResult.getText().toString();
            if (!result.isEmpty()) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, result);
                startActivity(Intent.createChooser(shareIntent, "Share sleep cycle"));
            }
        });

        btnReset.setOnClickListener(v -> {
            pickedHour = -1;
            pickedMinute = -1;
            timePicked = false;
            selectedTime.setText("");
            textResult.setText("");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            radioGroupGoal.clearCheck();
        });
    }

    // Given wake up time, suggest sleep times (subtract cycles)
    private String getSleepTimes(Date wakeTime) {
        int[] cycles = {6, 5, 4, 3};
        StringBuilder sb = new StringBuilder("To wake up at your chosen time, try sleeping at:\n\n");
        Calendar cal = Calendar.getInstance();
        for (int cycle : cycles) {
            cal.setTime(wakeTime);
            cal.add(Calendar.MINUTE, -cycle * 90 - 15); // 15 min to fall asleep
            sb.append(formatTime(cal.getTime())).append(" (").append(cycle).append(" cycles)\n");
        }
        sb.append("\n*Cycles are 90 minutes each. You may need ~15 minutes to fall asleep.");
        return sb.toString();
    }

    // Given sleep time, suggest wake up times (add cycles)
    private String getWakeUpTimes(Date sleepTime) {
        int[] cycles = {3, 4, 5, 6};
        StringBuilder sb = new StringBuilder("If you sleep at your chosen time, try waking up at:\n\n");
        Calendar cal = Calendar.getInstance();
        for (int cycle : cycles) {
            cal.setTime(sleepTime);
            cal.add(Calendar.MINUTE, cycle * 90 + 15); // 15 min to fall asleep
            sb.append(formatTime(cal.getTime())).append(" (").append(cycle).append(" cycles)\n");
        }
        sb.append("\n*Cycles are 90 minutes each. You may need ~15 minutes to fall asleep.");
        return sb.toString();
    }

    private String formatTime(Date date) {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date);
    }
}