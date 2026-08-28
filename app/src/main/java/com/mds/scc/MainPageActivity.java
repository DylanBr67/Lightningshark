package com.mds.scc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.SearchView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;

public class MainPageActivity extends AppCompatActivity {
//define components
    RecyclerView rvCars;
    CarAdapter carAdapter;
    List<Car> carList;
    SearchView searchView;

    @Override
    protected void onResume() {
        super.onResume();
        if (carAdapter != null) {
            carAdapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_page);
        //initialise
        rvCars = findViewById(R.id.rvCars);
        searchView = findViewById(R.id.searchView);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        //initialize car list and also inputs the car data for the car cards
        carList = new ArrayList<>();
        carList.add(new Car("Tesla", "$52/day", "5 Seat", "Auto", 52, R.drawable.teslaelectric));
        carList.add(new Car("BMW", "$89/day", "4 Seat", "Manual", 89, R.drawable.bmw));
        carList.add(new Car("Audi", "$129/day", "5 Seat", "Auto", 129,R.drawable.audi));
        carList.add(new Car("Mercedes", "$90/day", "5 Seat", "Auto", 90,R.drawable.merc));
        carList.add(new Car("Ford Mustang", "$48/day", "4 Seat", "Auto", 48,R.drawable.mustang));
        carList.add(new Car("Bugatti", "$1000/day", "2 Seat", "Auto", 1000,R.drawable.bug));
        carList.add(new Car("Lamborghini", "$250/day", "5 Seat", "Auto", 250,R.drawable.lambo));
        carList.add(new Car("Ferrari", "$435/day", "2 Seat", "Auto", 435,R.drawable.ferrari));
        carList.add(new Car("G-Wagon", "$150/day", "6 Seat", "Manual", 150,R.drawable.g_wagon));
        carList.add(new Car("Porsche 4x4", "$225/day", "5 Seat", "Auto", 225,R.drawable.porsche_4x4));
        carList.add(new Car("Range Rover", "$85/day", "5 Seat", "Auto", 85,R.drawable.rover));
        carList.add(new Car("Rolls Royce", "$750/day", "5 Seat", "Auto", 750,R.drawable.rolls));
        carList.add(new Car("McLaren", "$460/day", "2 Seat", "Auto", 460,R.drawable.mclaren));
        carList.add(new Car("Pagani", "$2500/day", "2 Seat", "Auto", 2500,R.drawable.pagani));
        carList.add(new Car("Corvette", "$200/day", "2 Seat", "Auto", 200,R.drawable.corv));
        carList.add(new Car("Hummer", "$119/day", "6 Seat", "Manual", 119,R.drawable.hummer));




        // this is for the recyclerview sets up the grid layout on how the cards will display
        carAdapter = new CarAdapter(carList);
        rvCars.setLayoutManager(new GridLayoutManager(this, 2));
        rvCars.setAdapter(carAdapter);

        //search function logic
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                carAdapter.filter(newText);
                return true;
            }
        });

        // makes the tab on the navigation bar clicked the active one so you don't click and reload the page
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
                //profile click redirect
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
                //booking click redirect
            } else if (id == R.id.nav_booking) {
                Intent intent = new Intent(this, Booking.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
                //contact click display pop up
            } else if (id == R.id.nav_contact) {
                showContactDialog();
                return true;
            }
            return false;
        });
    }
    //this shows the contact us pop up with the information below
    private void showContactDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Contact Us")
                .setMessage("Email: SkyCarCapital@rental.com\nPhone: +65 82634933\nOpening Hours: Monday - Saturday, 8AM - 6PM")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }
}