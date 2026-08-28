package com.mds.scc;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_page);

        ListView adminListView = findViewById(R.id.adminListView);
        MaterialButton btnResetAll = findViewById(R.id.btnResetAll);
        MaterialButton btnBackToLogin = findViewById(R.id.btnBackToLogin);

        SharedPreferences prefs = getSharedPreferences("Bookings", MODE_PRIVATE);
        String bookings = prefs.getString("bookedCars", "");

        List<String> rawEntries = new ArrayList<>();
        if (!bookings.isEmpty()) {
            rawEntries.addAll(Arrays.asList(bookings.split("\\|")));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.admin_item, rawEntries) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.admin_item, parent, false);
                }

                String entry = getItem(position);
                String[] parts = entry.split(":");

                TextView name = convertView.findViewById(R.id.itemCarName);
                TextView days = convertView.findViewById(R.id.itemDays);
                TextView price = convertView.findViewById(R.id.itemPrice);

                if (parts.length == 3) {
                    name.setText(parts[0].trim());
                    days.setText("Days: " + parts[1]);
                    price.setText("Total: $" + parts[2]);
                } else {
                    name.setText(entry);
                    days.setText("Legacy Data");
                    price.setText("");
                }
                return convertView;
            }
        };

        adminListView.setAdapter(adapter);

        adminListView.setOnItemClickListener((parent, view, position, id) -> {
            String entry = rawEntries.get(position);
            String carToClear = entry.split(":")[0].trim();
            
            getSharedPreferences("CarStatus", MODE_PRIVATE).edit().putBoolean(carToClear, true).apply();
            
            rawEntries.remove(position);
            updateBookingsString(prefs, rawEntries);

            Toast.makeText(this, carToClear + " is now available", Toast.LENGTH_SHORT).show();
            adapter.notifyDataSetChanged();
        });

        btnResetAll.setOnClickListener(v -> {
            prefs.edit().putString("bookedCars", "").apply();
            getSharedPreferences("CarStatus", MODE_PRIVATE).edit().clear().apply();
            rawEntries.clear();
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "System Reset: All cars available", Toast.LENGTH_SHORT).show();
        });

        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void updateBookingsString(SharedPreferences prefs, List<String> rawEntries) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rawEntries.size(); i++) {
            sb.append(rawEntries.get(i));
            if (i < rawEntries.size() - 1) sb.append("|");
        }
        prefs.edit().putString("bookedCars", sb.toString()).apply();
    }
}