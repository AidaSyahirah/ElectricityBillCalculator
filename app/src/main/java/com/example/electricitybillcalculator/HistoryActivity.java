package com.example.electricitybillcalculator;


import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.Intent;
import android.view.View;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.AdapterView;
import android.widget.Toast;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    Button buttonBack;

    DataHelper dbHelper;

    String[] billList;
    int[] billIdList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        buttonBack = findViewById(R.id.buttonBack);

        dbHelper = new DataHelper(this);

        // Display saved bills
        RefreshList();

        // Click a bill to view details
        listViewBills.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {

                    @Override
                    public void onItemClick(
                            AdapterView<?> parent, View view,
                            int position, long id) {

                        Intent intent = new Intent(
                                HistoryActivity.this,
                                DetailActivity.class
                        );

                        intent.putExtra("bill_id", billIdList[position]);

                        startActivity(intent);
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

    // Retrieve bills from SQLite database
    public void RefreshList() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM bills ORDER BY id DESC",
                null
        );

        billList = new String[cursor.getCount()];
        billIdList = new int[cursor.getCount()];

        int i = 0;

        if (cursor.moveToFirst()) {

            do {

                int billId = cursor.getInt(0);
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(5);

                billIdList[i] = billId;

                billList[i] = month + " - RM "
                        + String.format("%.2f", finalCost);

                i++;

            } while (cursor.moveToNext());
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        if (billList.length == 0) {

            Toast.makeText(
                    this,
                    "No saved bills available",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh list after returning from DetailActivity
        RefreshList();
    }
}
