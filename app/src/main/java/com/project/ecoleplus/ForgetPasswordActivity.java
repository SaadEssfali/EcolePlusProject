package com.project.ecoleplus;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.project.ecoleplus.databinding.ActivityForgetPasswordBinding;

public class ForgetPasswordActivity extends AppCompatActivity implements View.OnClickListener {
    ActivityForgetPasswordBinding  binding;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivityForgetPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mAuth=FirebaseAuth.getInstance();
        binding.sendlink.setOnClickListener(this);
        binding.Backbitton.setOnClickListener(this);


    }


    private void sendResetEmail(String email) {
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(ForgetPasswordActivity.this, "Reset email sent to " + email, Toast.LENGTH_SHORT).show();
                        // Optionally, navigate back to the login page
                        finish(); // Close the activity
                    } else {
                      //  Toast.makeText(ForgetPasswordActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onClick(View view) {
        if (view.getId()==R.id.sendlink){
        String email = binding.etEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(ForgetPasswordActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
        } else {
            sendResetEmail(email);
        }}
        if (view.getId()==R.id.Backbitton){

            Intent intent = new Intent(ForgetPasswordActivity.this, MainActivity.class);
            startActivity(intent);

        }
    }
}