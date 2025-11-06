package com.example.healthcare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BuyMedicineBookActivity extends AppCompatActivity {
    private EditText edname, edaddress, edcontact, edpincode;
    private Button btnBooking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_medicine_book);

        try {
            edname = findViewById(R.id.editTextBMBFullname);
            edaddress = findViewById(R.id.editTextBMBAddress);
            edcontact = findViewById(R.id.editTextBMBContact);
            edpincode = findViewById(R.id.editTextBMBPincode);
            btnBooking = findViewById(R.id.buttonBMBBooking);

            if (edname == null || edaddress == null || edcontact == null || 
                edpincode == null || btnBooking == null) {
                Toast.makeText(this, "Error: Could not initialize views", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = getIntent();
            if (intent == null) {
                Toast.makeText(this, "Error: Missing booking details", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            String[] price = intent.getStringExtra("price").split(java.util.regex.Pattern.quote(":"));
            String date = intent.getStringExtra("date");

            if (price.length < 2 || date == null) {
                Toast.makeText(this, "Error: Invalid price or date", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            btnBooking.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        // Validate input fields
                        String name = edname.getText().toString().trim();
                        String address = edaddress.getText().toString().trim();
                        String contact = edcontact.getText().toString().trim();
                        String pincode = edpincode.getText().toString().trim();

                        if (name.isEmpty() || address.isEmpty() || contact.isEmpty() || pincode.isEmpty()) {
                            Toast.makeText(getApplicationContext(), 
                                "Please fill all details", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!contact.matches("\\d{10}")) {
                            Toast.makeText(getApplicationContext(), 
                                "Please enter valid 10-digit contact number", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!pincode.matches("\\d{6}")) {
                            Toast.makeText(getApplicationContext(), 
                                "Please enter valid 6-digit pincode", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        SharedPreferences sharedpreferences = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
                        String username = sharedpreferences.getString("username", "").toString();

                        if (username.isEmpty()) {
                            Toast.makeText(getApplicationContext(), 
                                "Please login first", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Database db = new Database(getApplicationContext());
                        db.addOrder(
                            username,
                            name,
                            address,
                            contact,
                            Integer.parseInt(pincode),
                            date,
                            "", // time left blank
                            Float.parseFloat(price[1]),
                            "medicine"
                        );
                        db.removeCart(username, "medicine");

                        Toast.makeText(getApplicationContext(), 
                            "Your booking is done successfully", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(BuyMedicineBookActivity.this, HomeActivity.class));
                        finish();
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), 
                            "Error processing booking: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Error initializing Booking: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
