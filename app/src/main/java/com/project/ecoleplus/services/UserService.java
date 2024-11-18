package com.project.ecoleplus.services;


import android.util.Log;
import androidx.annotation.NonNull;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserService {

    private static final String TAG = "UserService";
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private UserServiceListener listener;

    public interface UserServiceListener {
        void onUserDataFetched(String name, String email, String role);
        void onError(Exception e);
    }

    public UserService(UserServiceListener listener) {
        this.mAuth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
        this.listener = listener;
    }

    public void fetchUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            db.collection("users").document(uid).get()
                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                            if (task.isSuccessful()) {
                                DocumentSnapshot document = task.getResult();
                                if (document.exists()) {
                                    String name = document.getString("name");
                                    String email = document.getString("email");
                                    String role = document.getString("role");

                                    listener.onUserDataFetched(name, email, role);
                                } else {
                                    Log.d(TAG, "No such document!");
                                    listener.onError(new Exception("No such document!"));
                                }
                            } else {
                                Log.w(TAG, "Get failed with ", task.getException());
                                listener.onError(task.getException());
                            }
                        }
                    });
        } else {
            listener.onError(new Exception("User not authenticated"));
        }
    }
}
