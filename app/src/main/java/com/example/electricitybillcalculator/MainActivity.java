package com.example.electricitybillcalculator;


import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnits;
    SeekBar seekBarRebate;

    TextView textRebate;
    TextView textTotal;
    TextView textFinal;

    Button buttonCalculate;
    Button buttonSave;
    Button buttonHistory;
    Button buttonAbout;

    DataHelper dbHelper;

    double totalCharges = 0;
    double finalCost = 0;

    int rebate = 0;
    int units = 0;

    String selectedMonth;
    boolean calculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);

        textRebate = findViewById(R.id.textRebate);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);

        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonHistory = findViewById(R.id.buttonHistory);
        buttonAbout = findViewById(R.id.buttonAbout);

        dbHelper = new DataHelper(this);

        buttonSave.setEnabled(false);

        // Month selection
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate SeekBar
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebate = progress;
                        textRebate.setText(progress + "%");

                        calculated = false;
                        buttonSave.setEnabled(false);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate Button
        buttonCalculate.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        String input = editUnits.getText().toString().trim();

                        if (input.isEmpty()) {
                            editUnits.setError(
                                    "Please enter electricity units");
                            return;
                        }

                        units = Integer.parseInt(input);

                        if (units < 1 || units > 1000) {
                            editUnits.setError(
                                    "Enter units between 1 and 1000");
                            return;
                        }

                        selectedMonth = spinnerMonth.getSelectedItem().toString();

                        calculateBill();

                        textTotal.setText(String.format(
                                "Total Charges: RM %.2f", totalCharges));

                        textFinal.setText(String.format(
                                "Final Cost: RM %.2f", finalCost));

                        calculated = true;
                        buttonSave.setEnabled(true);
                    }
                });

        // Save Button
        buttonSave.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        if (!calculated) {
                            Toast.makeText(MainActivity.this,
                                    "Please calculate the bill first",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        SQLiteDatabase db = dbHelper.getWritableDatabase();

                        db.execSQL(
                                "INSERT INTO bills(month, units, total, rebate, final_cost) VALUES(?,?,?,?,?)",
                                new Object[]{
                                        selectedMonth,
                                        units,
                                        totalCharges,
                                        rebate,
                                        finalCost
                                }
                        );

                        Toast.makeText(MainActivity.this,
                                "Bill successfully saved!",
                                Toast.LENGTH_SHORT).show();

                        buttonSave.setEnabled(false);
                        calculated = false;
                    }
                });

        // History Button
        buttonHistory.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        Intent intent = new Intent(
                                MainActivity.this,
                                HistoryActivity.class);

                        startActivity(intent);
                    }
                });

        // About Button
        buttonAbout.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        Intent intent = new Intent(
                                MainActivity.this,
                                AboutActivity.class);

                        startActivity(intent);
                    }
                });

    }

    // Electricity Bill Calculation
    private void calculateBill() {

        totalCharges = 0;

        if (units <= 200) {

            totalCharges = units * 0.218;

        } else if (units <= 300) {

            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        finalCost = totalCharges -
                (totalCharges * rebate / 100.0);
    }
}
