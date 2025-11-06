package com.example.healthcare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

public class HealthArticlesActivity extends AppCompatActivity {
    private String[][] health_details = {
            {"Walking Daily", "Walking is a great way to improve your health", "Regular walking can help maintain a healthy weight", "Reduces risk of heart disease", "Click More Details"},
            {"Home care of COVID-19", "Stay home and rest", "Monitor your symptoms", "Stay hydrated", "Click More Details"},
            {"Stop Smoking", "Quitting smoking improves health", "Reduces risk of lung disease", "Better breathing", "Click More Details"},
            {"Menstrual Cramps", "Natural remedies for cramps", "Exercise can help", "Stay hydrated", "Click More Details"},
            {"Healthy Gut", "Eat fiber-rich foods", "Stay hydrated", "Exercise regularly", "Click More Details"}
    };

    private int[] images = {
            R.drawable.health1,
            R.drawable.health2,
            R.drawable.health3,
            R.drawable.health4,
            R.drawable.health5
    };

    private HashMap<String, String> item;
    private ArrayList<HashMap<String, String>> list;
    private SimpleAdapter sa;
    private Button btnBack;
    private ListView lst;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_articles);

        try {
            lst = findViewById(R.id.listViewHA);
            btnBack = findViewById(R.id.buttonHADBack);

            if (lst == null || btnBack == null) {
                Toast.makeText(this, "Error: Could not initialize views", Toast.LENGTH_SHORT).show();
                return;
            }

            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(HealthArticlesActivity.this, HomeActivity.class));
                    finish();
                }
            });

            list = new ArrayList<>();
            for (int i = 0; i < health_details.length; i++) {
                item = new HashMap<>();
                item.put("line1", health_details[i][0]);
                item.put("line2", health_details[i][1]);
                item.put("line3", health_details[i][2]);
                item.put("line4", health_details[i][3]);
                item.put("line5", health_details[i][4]);
                list.add(item);
            }

            sa = new SimpleAdapter(this, list,
                    R.layout.multi_lines,
                    new String[]{"line1", "line2", "line3", "line4", "line5"},
                    new int[]{R.id.line_a, R.id.line_b, R.id.line_c, R.id.line_d, R.id.line_e}
            );

            lst.setAdapter(sa);

            lst.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                    try {
                        Intent it = new Intent(HealthArticlesActivity.this, HealthArticlesDetailsActivity.class);
                        it.putExtra("text1", health_details[i][0]);
                        it.putExtra("text2", images[i]);
                        startActivity(it);
                    } catch (Exception e) {
                        Toast.makeText(HealthArticlesActivity.this, 
                            "Error opening article details", Toast.LENGTH_SHORT).show();
                    }
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Error initializing Health Articles: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
}