package com.project.ecoleplus;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.project.ecoleplus.databinding.ActivitymainBinding;
import com.project.ecoleplus.databinding.DashboardActivityBinding;
import com.project.ecoleplus.services.UserService;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    private FirebaseAuth mAuth;
    ActivitymainBinding binding;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivitymainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mAuth = FirebaseAuth.getInstance();
        binding.signInButton.setOnClickListener(this);
        binding.forget.setOnClickListener(this);
    }


    @Override
    public void onClick(View view) {

            String email = binding.EmailTextInputEditText.getText().toString().trim();
            String password = binding.PasswordTextInputEditText.getText().toString().trim();

            if (view.getId() == R.id.sign_in_button) {
                boolean hasError = false;

                // Check if email is empty
                if (email.isEmpty()) {
                    binding.messageTextInputLayout.setError("Email cannot be empty"); // Set error under the TextInputLayout
                    hasError = true;
                } else if (!isValidEmail(email)) { // Check if email format is invalid
                    binding.messageTextInputLayout.setError("Invalid email format");
                    hasError = true;
                } else {
                    binding.messageTextInputLayout.setError(null); // Clear error if valid
                }

// Check if password is empty
                if (password.isEmpty()) {
                    binding.passwordTextInputLayout.setError("Password cannot be empty"); // Set error under the TextInputLayout
                    hasError = true;
                } else {
                    binding.passwordTextInputLayout.setError(null); // Clear error if valid
                }

// If there's any error, stop further execution
                if (hasError) {
                    return;
                }


                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    // Sign in success, update UI with the signed-in user's information
                                    Log.d(TAG, "signInWithEmail:success");
                                    FirebaseUser user = mAuth.getCurrentUser();
                                    if (user != null) {
                                        // Fetch user data
                                        fetchAndPassUserData(user.getUid());
                                    }


                                } else {
                                    // If sign in fails, display a message to the user.
                                    Log.w(TAG, "signInWithEmail:failure", task.getException());
                                    Toast.makeText(MainActivity.this, "Authentication failed.",
                                            Toast.LENGTH_SHORT).show();

                                }
                            }
                        });
            }

            if (view.getId()==R.id.forget){

                Intent intent = new Intent(MainActivity.this, ForgetPasswordActivity.class);
                startActivity(intent);

            }


        /*


        if (view.getId()==R.id.callus_button){
            String phoneNumber="06485112215";
            Intent callIntent=new Intent();
            callIntent.setAction(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(callIntent);
        }else {
            String url = "https://ismagi.ma/";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(Intent.createChooser(intent, "Select a browser"));
        }

*/

    }
    private void fetchAndPassUserData(String uid) {
        UserService userService = new UserService(new UserService.UserServiceListener() {
            @Override
            public void onUserDataFetched(String name, String email, String role) {
                Intent homeIntent = new Intent(MainActivity.this, DashboardActivity.class);
                homeIntent.putExtra("name", name);
                homeIntent.putExtra("email", email);
                homeIntent.putExtra("role", role);
                homeIntent.putExtra("userID",uid);
                Log.d(TAG,name);
                startActivity(homeIntent);
                finish();
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error fetching user data", e);
            }
        });
        userService.fetchUserData();
    }


    private boolean isValidEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}";
        return email.matches(emailPattern);
    }


}
