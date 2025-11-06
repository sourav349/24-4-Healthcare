package com.example.healthcare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HealthArticlesDetailsActivity extends AppCompatActivity {
    private TextView tv1;
    private ImageView img;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_articles_details);

        try {
            btnBack = findViewById(R.id.buttonHADBack);
            tv1 = findViewById(R.id.textViewHADTitle);
            img = findViewById(R.id.imageViewHAD);

            if (btnBack == null || tv1 == null || img == null) {
                Toast.makeText(this, "Error: Could not initialize views", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = getIntent();
            if (intent != null) {
                String title = intent.getStringExtra("text1");
                if (title != null) {
                    tv1.setText(title);
                }

                int imageResId = intent.getIntExtra("text2", 0);
                if (imageResId != 0) {
                    img.setImageResource(imageResId);
                }
            }

            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish(); // Go back to previous activity
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Error loading article details: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
}