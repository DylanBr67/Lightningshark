package com.mds.scc;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileActivity extends AppCompatActivity {

    TextView pName, pEmail, pNumber;
    MaterialButton btnLogout , btnEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        pEmail = findViewById(R.id.pEmail);
        pName = findViewById(R.id.pName);
        pNumber = findViewById(R.id.pNumber);
        btnLogout = findViewById(R.id.btnLogout);
        btnEdit = findViewById(R.id.btnEdit);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        //makes profile the open tab on navbar
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);

        //gets user profile and sends to display on profile page
        SharedPreferences sharedPreferences = getSharedPreferences("UserProfile", MODE_PRIVATE);
        String name = sharedPreferences.getString("userName", "No Name");
        String email = sharedPreferences.getString("userEmail", "No Email");
        String phoneNumber = sharedPreferences.getString("userPhone", "No Phone Number");

        pEmail.setText(email);
        pName.setText(name);
        pNumber.setText(phoneNumber);

        btnEdit.setOnClickListener(v -> {
            //edit name
            EditText editName = new EditText(ProfileActivity.this);
            editName.setHint("Enter Name");
            //edit number
            EditText editNumber = new EditText(ProfileActivity.this);
            editNumber.setHint("Enter Phone Number");

            LinearLayout layout = new LinearLayout(ProfileActivity.this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.addView(editName);
            layout.addView(editNumber);

            //the pop up for the user info editing option
            new AlertDialog.Builder(ProfileActivity.this)
                    .setTitle("Edit Profile Info")
                    .setView(layout)
                    .setPositiveButton("Save", (dialog, which) -> {
                        String newName = editName.getText().toString();
                        String newNumber = editNumber.getText().toString();

                        //this will save the new info into the shared preference
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        if (!newName.isEmpty()) {
                            editor.putString("userName", newName);
                            pName.setText(newName);
                        }
                        if (!newNumber.isEmpty()) {
                            editor.putString("userPhone", newNumber);
                            pNumber.setText(newNumber);
                        }
                        editor.apply();
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        btnLogout.setOnClickListener(v -> {
            //Sign out from Firebase
            FirebaseAuth.getInstance().signOut();

            //Clear saved profile preferences
            sharedPreferences.edit().clear().apply();

            //when u sign out this will take you to login
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        //navbar
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, MainPageActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                return true;
            } else if (id == R.id.nav_booking) {
                Intent intent = new Intent(this, Booking.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_contact) {
                showContactDialog();
                return true;
            }
            return false;
        });
    }
//pop up for contact info
    private void showContactDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Contact Us")
                .setMessage("Email: SkyCarCapital@rental.com\nPhone: +65 82634933\nOpening Hours: Monday - Saturday, 8AM - 6PM")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }
}