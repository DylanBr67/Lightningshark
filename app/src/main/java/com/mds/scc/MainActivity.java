package com.mds.scc;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;


public class MainActivity extends AppCompatActivity {

    //define the components
    TextInputEditText emailLogin, passwordLogin;
    TextView registerText;
    MaterialButton btnLogin;
    ImageButton btnGoogleLogin;

    //define the firebase and google sign-in
    FirebaseAuth mAuth;
    GoogleSignInClient mGoogleSignInClient;

    private static final int GOOGLE_SIGN_IN = 100;

    @Override
    protected void onStart() {
        super.onStart();
        //this is an auto login that sends the user to the car catalog page
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            startActivity(new Intent(MainActivity.this, MainPageActivity.class));
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

    //initializing the components
        registerText = findViewById(R.id.registerText);
        mAuth = FirebaseAuth.getInstance();
        emailLogin = findViewById(R.id.emailLogin);
        passwordLogin = findViewById(R.id.passwordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        //this will put the user to registration screen when they click the register textview
        registerText.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    //this is the button for the email login page with error message in case both fields arent input
    btnLogin.setOnClickListener(v -> {
            String email = emailLogin.getText().toString().trim();
            String password = passwordLogin.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter both email and password", Toast.LENGTH_SHORT).show();
                return;
            }
            //sets admin email credentails so it takes to separate page
            String adminEmail = "admin@email.com";
            String adminPassword = "admin";

            if (email.equals(adminEmail) && password.equals(adminPassword)) {
                // Admin login successful
                Toast.makeText(this, "Admin login successful", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, AdminActivity.class));
                finish();
                return;
            }



            //this is the firebase login email option
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            //instead of a databse it saves the dta locally
                            saveUserDataToPreferences(user.getEmail(), "82634933");
                            //toast for display a message for the user dependant on the outcome and input
                            Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(MainActivity.this, MainPageActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
        //google sing in config
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this,gso);
//google button click
        btnGoogleLogin.setOnClickListener(v -> {
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, GOOGLE_SIGN_IN);
        });
    }

   @Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    //this is what grabs your google email
    if (requestCode == GOOGLE_SIGN_IN) {
        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
        try {
            //lets firebase know the sign in was a success
            GoogleSignInAccount account = task.getResult(ApiException.class);
            firebaseAuthWithGoogle(account.getIdToken());
        } catch (ApiException e) {
            Toast.makeText(this, "Google sign in failed", Toast.LENGTH_SHORT).show();
            }

        }

    }
    //connects firebase and google
    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        if (user != null && user.getEmail() != null) saveUserDataToPreferences(user.getEmail(), user.getPhoneNumber());
                        Toast.makeText(this, "Google sign in successful", Toast.LENGTH_SHORT).show();
                        saveUserDataToPreferences(user.getEmail(), "82654933");
                        startActivity(new Intent(MainActivity.this, MainPageActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Google sign in failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    //local storage for details instead of external database
    //directly below takes the character before the user email and sets it to their profile name
    private void saveUserDataToPreferences(String email, String phoneNumber) {
        String extractedName = email.contains("@") ? email.split("@")[0] : email;

        SharedPreferences sharedPref = getSharedPreferences("UserProfile", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();

        editor.putString("userName", extractedName);
        editor.putString("userEmail", email);
        editor.putString("userPhone", (phoneNumber != null && !phoneNumber.isEmpty()) ? phoneNumber : "Not Provided");
        editor.apply();
    }




}
