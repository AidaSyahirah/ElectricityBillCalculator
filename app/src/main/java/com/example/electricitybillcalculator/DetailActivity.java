package com.example.electricitybillcalculator;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;

public class DetailActivity extends AppCompatActivity {

    EditText editMonth;
    EditText editUnits;
    EditText editTotal;
    EditText editRebate;
    EditText editFinal;

    Button buttonUpdate;
    Button buttonDelete;
    Button buttonBack;

    DataHelper dbHelper;

    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Connect XML components
        editMonth = findViewById(R.id.editMonth);
        editUnits = findViewById(R.id.editUnits);
        editTotal = findViewById(R.id.editTotal);
        editRebate = findViewById(R.id.editRebate);
        editFinal = findViewById(R.id.editFinal);

        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonDelete = findViewById(R.id.buttonDelete);
        buttonBack = findViewById(R.id.buttonBack);

        dbHelper = new DataHelper(this);

        // Get selected bill ID from HistoryActivity
        billId = getIntent().getIntExtra("bill_id", -1);

        // Display selected bill information
        LoadBillDetails();

        // Update Button
        buttonUpdate.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        String month = editMonth.getText().toString().trim();
                        String unitsInput = editUnits.getText().toString().trim();
                        String totalInput = editTotal.getText().toString().trim();
                        String rebateInput = editRebate.getText().toString().trim();
                        String finalInput = editFinal.getText().toString().trim();

                        if (month.isEmpty() || unitsInput.isEmpty()
                                || totalInput.isEmpty()
                                || rebateInput.isEmpty()
                                || finalInput.isEmpty()) {

                            Toast.makeText(
                                    DetailActivity.this,
                                    "Please complete all information",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        try {

                            int units = Integer.parseInt(unitsInput);
                            double total = Double.parseDouble(totalInput);
                            double rebate = Double.parseDouble(rebateInput);
                            double finalCost = Double.parseDouble(finalInput);

                            if (units < 1 || units > 1000
                                    || total < 0 || rebate < 0
                                    || rebate > 5 || finalCost < 0) {

                                Toast.makeText(
                                        DetailActivity.this,
                                        "Please enter valid information",
                                        Toast.LENGTH_SHORT
                                ).show();

                                return;
                            }

                            SQLiteDatabase db =
                                    dbHelper.getWritableDatabase();

                            ContentValues values = new ContentValues();

                            values.put("month", month);
                            values.put("units", units);
                            values.put("total", total);
                            values.put("rebate", rebate);
                            values.put("final_cost", finalCost);

                            db.update(
                                    "bills",
                                    values,
                                    "id = ?",
                                    new String[]{String.valueOf(billId)}
                            );

                            Toast.makeText(
                                    DetailActivity.this,
                                    "Bill successfully updated",
                                    Toast.LENGTH_SHORT
                            ).show();

                            finish();

                        } catch (NumberFormatException e) {

                            Toast.makeText(
                                    DetailActivity.this,
                                    "Please enter valid numbers",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                });

        // Delete Button
        buttonDelete.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        SQLiteDatabase db =
                                dbHelper.getWritableDatabase();

                        db.delete(
                                "bills",
                                "id = ?",
                                new String[]{String.valueOf(billId)}
                        );

                        Toast.makeText(
                                DetailActivity.this,
                                "Bill successfully deleted",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    }
                });

        // Back Button
        buttonBack.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        finish();
                    }
                });
    }

    // Retrieve selected bill from database
    private void LoadBillDetails() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(billId)}
        );

        if (cursor.moveToFirst()) {

            editMonth.setText(cursor.getString(1));

            editUnits.setText(
                    String.valueOf(cursor.getInt(2))
            );

            editTotal.setText(
                    String.format("%.2f", cursor.getDouble(3))
            );

            editRebate.setText(
                    String.valueOf(cursor.getDouble(4))
            );

            editFinal.setText(
                    String.format("%.2f", cursor.getDouble(5))
            );

        } else {

            Toast.makeText(
                    this,
                    "Bill record not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }

        cursor.close();
    }
}
