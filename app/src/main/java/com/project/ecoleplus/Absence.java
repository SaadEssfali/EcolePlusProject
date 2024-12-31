package com.project.ecoleplus;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.project.ecoleplus.databinding.FragmentAbsenceBinding;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;



public class Absence extends Fragment {
    FragmentAbsenceBinding binding ;
    private TextView totalAbsences, justifiedAbsences;
    private CalendarView calendarView ;
    private FirebaseFirestore db ;
    private FirebaseAuth auth ;
    private HashSet<String> absenceDates = new HashSet<>();



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAbsenceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        totalAbsences = binding.totalAbsences;
        justifiedAbsences = binding.absenceJustifie;
        calendarView = binding.Calendar;

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid():null;

        if(userId == null){
            Toast.makeText(getContext(), "utilisateur non authentifie", Toast.LENGTH_SHORT).show();
            return;
        }
    loadAbsenceData(userId);

    }

    private void loadAbsenceData(String userId) {
        db.collection("users").document(userId).collection("absences").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                int totalAbsenceCount = 0;
                int justifiedAbsenceCount = 0;

                absenceDates.clear();

                for (DocumentSnapshot document : task.getResult()) {
                    try {
                        // Gestion du champ 'date' de type Timestamp
                        com.google.firebase.Timestamp timestamp = document.getTimestamp("date");
                        String date = null;

                        if (timestamp != null) {
                            date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(timestamp.toDate());
                            totalAbsenceCount++;
                            absenceDates.add(date);
                        }

                        Boolean verifier = document.getBoolean("verifier");
                        if (verifier != null && verifier) {
                            justifiedAbsenceCount++;
                        }

                    } catch (Exception e) {
                        Log.e("AbsenceData", "Erreur lors du traitement du document : " + document.getId(), e);
                    }
                }

                // Mise à jour des TextViews après traitement
                totalAbsences.setText("Nombre total d'absences : " + totalAbsenceCount);
                justifiedAbsences.setText("Nombre d'absences justifiées : " + justifiedAbsenceCount);
                highlightAbsenceDates();

            } else {
                Toast.makeText(getContext(), "Échec de récupération des données", Toast.LENGTH_SHORT).show();
                Log.e("AbsenceData", "Erreur Firebase : ", task.getException());
            }
        });
    }

    private void highlightAbsenceDates() {
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String selectedDate = String.format(Locale.getDefault(), "%02d-%02d-%d", dayOfMonth, month + 1, year);

            if (absenceDates.contains(selectedDate)) {
                view.setBackgroundColor(getResources().getColor(R.color.colors)); // Couleur personnalisée pour l'absence
                Toast.makeText(getContext(), "Absent ce jour-là : " + selectedDate, Toast.LENGTH_SHORT).show();
            } else {
                view.setBackgroundColor(getResources().getColor(android.R.color.transparent)); // Réinitialiser la couleur
                Toast.makeText(getContext(), "Pas d'absence ce jour-là", Toast.LENGTH_SHORT).show();
            }
        });
    }


}