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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Booking extends AppCompatActivity {

    ListView bookingListView;
    MaterialButton buttonClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        bookingListView = findViewById(R.id.bookingListView);
        buttonClear = findViewById(R.id.buttonClear);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        SharedPreferences prefs = getSharedPreferences("Bookings", MODE_PRIVATE);
        String bookings = prefs.getString("bookedCars", "");

        List<String> rawEntries = new ArrayList<>();
        if (!bookings.isEmpty()) {
            rawEntries.addAll(Arrays.asList(bookings.split("\\|")));
        }
        //this displays the booking info of the car like days, price, name
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.admin_item, rawEntries) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.admin_item, parent, false);
                }

                String[] parts = getItem(position).split(":");
                TextView name = convertView.findViewById(R.id.itemCarName);
                TextView days = convertView.findViewById(R.id.itemDays);
                TextView price = convertView.findViewById(R.id.itemPrice);

                if (parts.length == 3) {
                    name.setText(parts[0]);
                    days.setText("Days: " + parts[1]);
                    price.setText("Total: $" + parts[2]);
                }
                return convertView;
            }
        };
        //sets listview for the booking page
        bookingListView.setAdapter(adapter);
        //clear bookings
        buttonClear.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            rawEntries.clear();
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Bookings cleared.", Toast.LENGTH_SHORT).show();
        });

        bottomNavigationView.setSelectedItemId(R.id.nav_booking);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, MainPageActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_contact) {
                showContactDialog();
                return true;
            }
            return true;
        });
    }

    private void showContactDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Contact Us")
                .setMessage("Email: SkyCarCapital@rental.com\nPhone: +65 82634933\nOpening Hours: Monday - Saturday, 8AM - 6PM")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }
}