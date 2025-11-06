package com.example.healthcare;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class CartBuyMedicineActivity extends AppCompatActivity {
    private HashMap<String, String> item;
    private ArrayList<HashMap<String, String>> list;
    private SimpleAdapter sa;
    private TextView tvTotal;
    private ListView lst;
    private DatePickerDialog datePickerDialog;
    private Button dateButton, btnCheckout, btnBack;
    private String[][] packages = {};
    private float totalAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart_buy_medicine);

        try {
            dateButton = findViewById(R.id.buttonBMCartDate);
            btnCheckout = findViewById(R.id.buttonBMCartCheckout);
            btnBack = findViewById(R.id.buttonBMCartBack);
            tvTotal = findViewById(R.id.textViewBMCartTotalCost);
            lst = findViewById(R.id.listViewHA);

            if (dateButton == null || btnCheckout == null || btnBack == null || 
                tvTotal == null || lst == null) {
                Toast.makeText(this, "Error: Could not initialize views", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences sharedpreferences = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
            String username = sharedpreferences.getString("username", "").toString();

            if (username.isEmpty()) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            Database db = new Database(getApplicationContext());
            ArrayList<String> dbData = db.getCartData(username, "medicine");

            if (dbData == null || dbData.isEmpty()) {
                Toast.makeText(this, "No items in cart", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            packages = new String[dbData.size()][5];
            for (int i = 0; i < packages.length; i++) {
                String arrData = dbData.get(i);
                String[] strData = arrData.split(java.util.regex.Pattern.quote("$"));
                if (strData.length >= 2) {
                    packages[i][0] = strData[0];
                    packages[i][4] = "Cost: ₹" + strData[1] + "/-";
                    totalAmount += Float.parseFloat(strData[1]);
                }
            }
            tvTotal.setText("Total Cost: ₹" + totalAmount + "/-");

            list = new ArrayList<>();
            for (int i = 0; i < packages.length; i++) {
                item = new HashMap<>();
                item.put("line1", packages[i][0]);
                item.put("line2", packages[i][1]);
                item.put("line3", packages[i][2]);
                item.put("line4", packages[i][3]);
                item.put("line5", packages[i][4]);
                list.add(item);
            }

            sa = new SimpleAdapter(this, list,
                    R.layout.multi_lines,
                    new String[]{"line1", "line2", "line3", "line4", "line5"},
                    new int[]{R.id.line_a, R.id.line_b, R.id.line_c, R.id.line_d, R.id.line_e});
            lst.setAdapter(sa);

            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });

            btnCheckout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (dateButton.getText().toString().equals("Select Date")) {
                        Toast.makeText(CartBuyMedicineActivity.this, 
                            "Please select delivery date", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent it = new Intent(CartBuyMedicineActivity.this, BuyMedicineBookActivity.class);
                    it.putExtra("price", tvTotal.getText().toString());
                    it.putExtra("date", dateButton.getText().toString());
                    startActivity(it);
                }
            });

            // Initialize DatePicker
            initDatePicker();
            dateButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    datePickerDialog.show();
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Error initializing Cart: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initDatePicker() {
        DatePickerDialog.OnDateSetListener dateSetListener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                month = month + 1;
                dateButton.setText(day + "/" + month + "/" + year);
            }
        };

        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        int style = AlertDialog.THEME_HOLO_DARK;

        datePickerDialog = new DatePickerDialog(this, style, dateSetListener, year, month, day);
        datePickerDialog.getDatePicker().setMinDate(cal.getTimeInMillis() + 86400000); // only future dates
    }
}