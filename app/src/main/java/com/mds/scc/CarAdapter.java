package com.mds.scc;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class CarAdapter extends RecyclerView.Adapter<CarAdapter.CarViewHolder> {

    //make lists for car details
    private final List<Car> carList;
    private final List<Car> originalList;

    public CarAdapter(List<Car> carList) {
        //display main car list
        this.carList = carList;
        //used for search function
        this.originalList = new ArrayList<>(carList);
    }

    @NonNull
    @Override
    public CarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.car_card, parent, false);
        return new CarViewHolder(view);
    }

    @Override//how the car card has correct data filled in
    public void onBindViewHolder(@NonNull CarViewHolder holder, int position) {
        Car car = carList.get(position);
        //car details for the user interface
        holder.carName.setText(car.getName());
        holder.carPrice.setText(car.getPrice());
        holder.carSeats.setText(car.getSeats());
        holder.carTransmission.setText(car.getTransmission());
        holder.carImg.setImageResource(car.getCarImage());

        SharedPreferences statusPrefs = holder.itemView.getContext()
                .getSharedPreferences("CarStatus", Context.MODE_PRIVATE);

        boolean isAvailable = statusPrefs.getBoolean(car.getName(), true);
        if (!isAvailable) {
            holder.btnBook.setText("Unavailable");
            holder.btnBook.setEnabled(false);
        } else {
            holder.btnBook.setText("Book");
            holder.btnBook.setEnabled(true);
        }
        holder.btnBook.setOnClickListener(v -> {
            Context context = v.getContext();
            boolean availableNow = context.getSharedPreferences("CarStatus", Context.MODE_PRIVATE)
                    .getBoolean(car.getName(), true);
            if (!availableNow) {
                Toast.makeText(context, "This car is already rented.", Toast.LENGTH_SHORT).show();
                return;
            }

            //this is for booking details so the user can input days
            EditText daysInput = new EditText(context);
            daysInput.setHint("Enter number of days");
            daysInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        //this displays the actual pop up for booking days
            new AlertDialog.Builder(context)
                    .setTitle("Book " + car.getName())
                    .setView(daysInput)
                    .setPositiveButton("Book", (dialog, which) -> {
                        String daysStr = daysInput.getText().toString();
                        if (daysStr.isEmpty()) {
                            Toast.makeText(context, "Please enter the number of days.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        //this is the calculation for total price using days x car price
                        int days = Integer.parseInt(daysStr);
                        int totalPrice = days * car.getDaytotalprice();
                        // Local storage for the booking details (Clean format: Name:Days:Price)
                        SharedPreferences sharedPreferences = context.getSharedPreferences("Bookings", Context.MODE_PRIVATE);
                        String bookings = sharedPreferences.getString("bookedCars", "");
                        
                        String newEntry = car.getName() + ":" + days + ":" + totalPrice;
                        String updatedBookings = bookings.isEmpty() ? newEntry : bookings + "|" + newEntry;

                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("bookedCars", updatedBookings);
                        editor.apply();

                        // Mark car as unavailable in CarStatus
                        SharedPreferences statusPrefsNew = context.getSharedPreferences("CarStatus", Context.MODE_PRIVATE);
                        statusPrefsNew.edit().putBoolean(car.getName(), false).apply();

                        Toast.makeText(context, "Car booked successfully!", Toast.LENGTH_SHORT).show();
                        
                        // Notify adapter that data changed to update button state
                        notifyItemChanged(position);

                        //redirect to booking screen with the details displayed
                        Intent intent = new Intent(context, Booking.class);
                        intent.putExtra("carName", car.getName());
                        intent.putExtra("days", days);
                        intent.putExtra("totalPrice", totalPrice);
                        context.startActivity(intent);
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }
    @Override
    public int getItemCount() {
        return carList.size();
    }

    public void filter(String query) {
        carList.clear();
        if (query.isEmpty()) {
            carList.addAll(originalList);
        } else {
            String filterPattern = query.toLowerCase().trim();
            for (Car car : originalList) {
                if (car.getName().toLowerCase().contains(filterPattern)) {
                    carList.add(car);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class CarViewHolder extends RecyclerView.ViewHolder {
        final TextView carName, carPrice, carSeats, carTransmission;
        final ImageView carImg;
        final MaterialButton btnBook;
        //this is initialising for the car card
        CarViewHolder(@NonNull View itemView) {
            super(itemView);
            carName = itemView.findViewById(R.id.carName);
            carPrice = itemView.findViewById(R.id.carPrice);
            carSeats = itemView.findViewById(R.id.carSeats);
            carTransmission = itemView.findViewById(R.id.carTransmission);
            carImg = itemView.findViewById(R.id.carImg);
            btnBook = itemView.findViewById(R.id.btnBook);
        }
    }
}