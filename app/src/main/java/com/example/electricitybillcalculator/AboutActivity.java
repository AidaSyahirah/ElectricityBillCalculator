package com.example.electricitybillcalculator;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Button;
import android.content.Intent;
import android.net.Uri;

public class AboutActivity extends AppCompatActivity {

    TextView textGithub;
    Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        textGithub = findViewById(R.id.textGithub);
        buttonBack = findViewById(R.id.buttonBack);

        // Clickable GitHub URL
        textGithub.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        String githubUrl =
                                "https://github.com/AidaSyahirah";

                        Intent intent = new Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(githubUrl)
                        );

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
}
