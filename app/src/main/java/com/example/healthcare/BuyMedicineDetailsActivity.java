package com.example.healthcare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BuyMedicineDetailsActivity extends AppCompatActivity {

    TextView tvPackageName, tvTotalCost;
    EditText edDetails;
    Button btnBack, btnAddToCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_medicine_details);

        try {
            tvPackageName = findViewById(R.id.textViewBMCartTitle);
            edDetails = findViewById(R.id.listViewHA);
            tvTotalCost = findViewById(R.id.textViewBMCartTotalCost);
            btnBack = findViewById(R.id.buttonBMDBack);
            btnAddToCart = findViewById(R.id.buttonBMDAddToCart);

            if (tvPackageName == null || edDetails == null || tvTotalCost == null || 
                btnBack == null || btnAddToCart == null) {
                Toast.makeText(this, "Error: Could not initialize views", Toast.LENGTH_SHORT).show();
                return;
            }

            // Make the details text non-editable
            edDetails.setKeyListener(null);

            // Get the data from the intent
            Intent intent = getIntent();
            if (intent != null) {
                String name = intent.getStringExtra("text1");
                String details = intent.getStringExtra("text2");
                String price = intent.getStringExtra("text3");

                if (name != null && details != null && price != null) {
                    tvPackageName.setText(name);
                    edDetails.setText(details);
                    tvTotalCost.setText("Total Cost: ₹" + price + "/-");
                } else {
                    Toast.makeText(this, "Error: Missing medicine details", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
            }

            // Navigate back to previous activity
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });

            // Add product to cart
            btnAddToCart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        SharedPreferences sharedpreferences = getSharedPreferences("shared_prefs", Context.MODE_PRIVATE);
                        String username = sharedpreferences.getString("username", "").toString();

                        if (username.isEmpty()) {
                            Toast.makeText(getApplicationContext(), "Please login first", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Get product name and price
                        String product = tvPackageName.getText().toString();
                        String priceStr = intent.getStringExtra("text3");
                        if (priceStr == null) {
                            Toast.makeText(getApplicationContext(), "Error: Invalid price", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        float price = Float.parseFloat(priceStr);

                        // Create Database instance
                        Database db = new Database(getApplicationContext());

                        // Check if the product is already in the cart
                        if (db.checkCart(username, product) == 1) {
                            Toast.makeText(getApplicationContext(), "Product Already Added", Toast.LENGTH_SHORT).show();
                        } else {
                            db.addCart(username, product, price, "medicine");
                            Toast.makeText(getApplicationContext(), "Record Inserted to Cart", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), 
                            "Error adding to cart: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Error initializing Buy Medicine Details: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
