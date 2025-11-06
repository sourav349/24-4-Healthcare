package com.example.healthcare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.appcompat.app.AppCompatActivity;

public class OrderDetailsActivity extends AppCompatActivity {

    private String[][] order_details = {};
    private HashMap<String, String> item;
    private List<Map<String, String>> list;
    private ListView lst;
    private Button btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);
        
        try {
            btn = findViewById(R.id.buttonBMDBack);
            lst = findViewById(R.id.listViewHA);
            
            if (btn == null || lst == null) {
                Toast.makeText(this, "Error: Could not initialize views", Toast.LENGTH_SHORT).show();
                return;
            }

            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });

            SharedPreferences sharedPreferences = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
            String username = sharedPreferences.getString("username", "").toString();

            if (username.isEmpty()) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            Database db = new Database(getApplicationContext());
            ArrayList<String> dbData = db.getOrderData(username);

            if (dbData == null || dbData.isEmpty()) {
                Toast.makeText(this, "No orders found", Toast.LENGTH_SHORT).show();
                return;
            }

            order_details = new String[dbData.size()][];
            for(int i = 0; i < order_details.length; i++) {
                order_details[i] = new String[5];
                String arrData = dbData.get(i);
                String[] strData = arrData.split(java.util.regex.Pattern.quote("$"));
                
                if (strData.length >= 8) {
                    order_details[i][0] = strData[0];
                    order_details[i][1] = strData[1];
                    if(strData[7].compareTo("medicine") == 0) {
                        order_details[i][3] = "Del : " + strData[4];
                    } else {
                        order_details[i][3] = "Del : " + strData[4] + " " + strData[5];
                    }
                    order_details[i][2] = "₹" + strData[6];
                    order_details[i][4] = strData[7];
                }
            }

            list = new ArrayList<>();
            for(int i = 0; i < order_details.length; i++) {
                item = new HashMap<>();
                item.put("line1", order_details[i][0]);
                item.put("line2", order_details[i][1]);
                item.put("line3", order_details[i][2]);
                item.put("line4", order_details[i][3]);
                item.put("line5", order_details[i][4]);
                list.add(item);
            }

            SimpleAdapter sa = new SimpleAdapter(this, list,
                    R.layout.multi_lines,
                    new String[]{"line1", "line2", "line3", "line4", "line5"},
                    new int[]{R.id.line_a, R.id.line_b, R.id.line_c, R.id.line_d, R.id.line_e});
            lst.setAdapter(sa);

        } catch (Exception e) {
            Toast.makeText(this, "Error loading orders: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}