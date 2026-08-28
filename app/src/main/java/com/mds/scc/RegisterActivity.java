package com.mds.scc;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {
//define components
    TextInputEditText emailRegister, passwordRegister, nameRegister;
    MaterialButton btnRegister;
    TextView backToLogin;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
//initialise
        mAuth = FirebaseAuth.getInstance();
        nameRegister = findViewById(R.id.nameRegister);
        emailRegister = findViewById(R.id.emailRegister);
        passwordRegister = findViewById(R.id.passwordRegister);
        btnRegister = findViewById(R.id.btnRegister);
        backToLogin = findViewById(R.id.backToLogin);
        //back to login textview click
        backToLogin.setOnClickListener(v -> {
            finish();
        });
        //button click for register
        btnRegister.setOnClickListener(v -> {
            String name = nameRegister.getText().toString().trim();
            String email = emailRegister.getText().toString().trim();
            String password = passwordRegister.getText().toString().trim();
            //make sure the email, password and name fields are filled in
            if (email.isEmpty() || password.isEmpty() || name.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            //takes the used email and registers them with firebase
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            saveUserData(name, email);
                            Toast.makeText(this, "Account Registration Successful", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(RegisterActivity.this, MainPageActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Account Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
    //saves the email, name, password and sends them to profile
    private void saveUserData(String name, String email) {
        SharedPreferences sharedPref = getSharedPreferences("UserProfile", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("userName", name);
        editor.putString("userEmail", email);
        editor.putString("userPhone", "Not Provided");
        editor.apply();
    }
}