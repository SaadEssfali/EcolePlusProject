package com.project.ecoleplus;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.project.ecoleplus.databinding.FragmentAccountBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.SimpleTimeZone;


public class Account extends Fragment {
    FragmentAccountBinding binding;
    private FirebaseFirestore db ;
    private FirebaseAuth auth;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Initialiser le binding correctement
        binding = FragmentAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialiser Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        if (userId == null) {
            Toast.makeText(getContext(), "Utilisateur non authentifié", Toast.LENGTH_SHORT).show();
            return;
        }

        //donnees depuis firebase
        db.collection("users").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    Log.d("AccountFragment", "Données récupérées : " + document.getData());

                    binding.studentName.setText(document.getString("name"));
                    binding.studentEmail.setText(document.getString("email"));
                    binding.studentGender.setText(document.getString("gender") );
                    binding.studentNumber.setText(document.getString("telephone"));

                    Object classField = document.get("class");
                    if (classField instanceof DocumentReference) {
                        DocumentReference classRef = (DocumentReference) classField;
                        classRef.get().addOnSuccessListener(classSnapshot -> {
                            if (classSnapshot.exists()) {
                                String className = classSnapshot.getString("level");
                                binding.studentClass.setText(className != null ? className : "Classe non définie");
                            } else {
                                binding.studentClass.setText("Classe non trouvée");
                            }
                        }).addOnFailureListener(e -> binding.studentClass.setText("Erreur de récupération de classe"));
                    } else {
                        binding.studentClass.setText("Classe non valide");
                    }

                    Timestamp timestamp = document.getTimestamp("birthday");
                    if (timestamp != null) {
                        Date birthday = timestamp.toDate();
                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                        binding.studentBirthday.setText(sdf.format(birthday));
                    } else {
                        binding.studentBirthday.setText("Date de naissance non définie");
                    }
                } else {
                    Toast.makeText(getContext(), "Données non trouvées pour l'utilisateur", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Erreur lors du chargement des données", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(getContext(), "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Libérer le binding
        binding = null;
    }
}