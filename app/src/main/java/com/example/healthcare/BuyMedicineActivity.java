package com.example.healthcare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;

public class BuyMedicineActivity extends AppCompatActivity {
    private String[][] packages = {
            {"Uprise-D3 1000IU Capsule", "Vitamin D3 supplement", "Supports bone health", "Reduces fatigue", "50"},
            {"HealthVit Chromium Picolinate 200mcg Capsule", "Mineral supplement", "Supports blood sugar", "Boosts immunity", "305"},
            {"Vitamin B Complex Capsules", "Essential vitamins", "Supports nervous system", "Red blood cell formation", "448"},
            {"Inlife Vitamin E Wheat Germ Oil Capsule", "Skin health supplement", "Reduces blemishes", "UV protection", "539"},
            {"Dolo 650 Tablet", "Pain relief", "Fever reduction", "Anti-inflammatory", "30"},
            {"Crocin 650 Advance Tablet", "Pain relief", "Fever reduction", "Suitable for heart patients", "50"},
            {"Strepsils Medicated Lozenges", "Throat relief", "Antibacterial", "Soothes sore throat", "40"},
            {"Tata 1mg Calcium + Vitamin D3", "Bone health", "Joint flexibility", "Prevents osteoporosis", "30"},
            {"Feronia - XT Tablet", "Iron supplement", "Reduces deficiency", "Supports blood health", "130"}
    };

    private String[] package_details = {
            "Building and keeping the bones & teeth strong\nReducing Fatigue/stress and muscular pains\nBoosts immunity and energy levels",
            "Boosting immunity and increasing resistance against infection\nChromium is an essential trace mineral that plays an important role in helping insulin regulate blood sugar levels\nSupports overall metabolic health",
            "Provides relief from vitamin B deficiencies\nHelps in formation of red blood cells\nMaintains healthy nervous system\nSupports energy production",
            "It promotes health as well as skin benefit\nIt helps reduce skin blemish and pigmentation\nIt acts as safeguard the skin from the harsh UVAs and UVBs rays\nImproves skin texture and appearance",
            "Dolo 650 Tablet helps relieve pain and fever by blocking the release of certain chemical messengers responsible for fever and pain\nFast acting and effective\nSuitable for adults and children above 12 years",
            "Helps relieve fever and bring down a high temperature\nSuitable for people with a heart condition on high blood pressure\nProvides quick relief from pain and fever",
            "Relieves the symptoms of a bacterial throat infection and soothes the recovery process\nProvides a warm and comforting feeling during sore throat\nContains natural ingredients for throat relief",
            "Reduces the risk of calcium deficiency, Rickets, and Osteoporosis\nPromotes mobility and flexibility of joints\nSupports overall bone health",
            "Helps to reduce the iron deficiency due to chronic blood loss or low intake of iron\nSupports healthy blood formation\nImproves energy levels and reduces fatigue"
    };

    private ArrayList<HashMap<String, String>> list;
    private SimpleAdapter sa;
    private ListView lst;
    private Button btnBack, btnGoToCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_medicine);

        try {
            lst = findViewById(R.id.listViewHA);
            btnBack = findViewById(R.id.buttonHADBack);
            btnGoToCart = findViewById(R.id.buttonBMGoToCart);

            if (lst == null || btnBack == null || btnGoToCart == null) {
                Toast.makeText(this, "Error: Could not initialize views", Toast.LENGTH_SHORT).show();
                return;
            }

            btnGoToCart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(BuyMedicineActivity.this, CartBuyMedicineActivity.class));
                }
            });

            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish(); // Go back to previous activity
                }
            });

            list = new ArrayList<>();
            for (int i = 0; i < packages.length; i++) {
                HashMap<String, String> item = new HashMap<>();
                item.put("line1", packages[i][0]);
                item.put("line2", packages[i][1]);
                item.put("line3", packages[i][2]);
                item.put("line4", packages[i][3]);
                item.put("line5", "Total Cost: ₹" + packages[i][4] + "/-");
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
                        Intent it = new Intent(BuyMedicineActivity.this, BuyMedicineDetailsActivity.class);
                        it.putExtra("text1", packages[i][0]);
                        it.putExtra("text2", package_details[i]);
                        it.putExtra("text3", packages[i][4]);
                        startActivity(it);
                    } catch (Exception e) {
                        Toast.makeText(BuyMedicineActivity.this, 
                            "Error opening medicine details", Toast.LENGTH_SHORT).show();
                    }
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Error initializing Buy Medicine: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
}
