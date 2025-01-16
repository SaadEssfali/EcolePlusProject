package com.project.ecoleplus;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.project.ecoleplus.Adapter.AbsenceAdapter;
import com.project.ecoleplus.databinding.FragmentAbsenceBinding;
import com.project.ecoleplus.services.AbsenceModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;


public class Absence extends Fragment {
    FragmentAbsenceBinding binding ;
    private TextView totalAbsences, justifiedAbsences;
    private FirebaseFirestore db ;
    private FirebaseAuth auth ;
    private HashSet<String> absenceDatess = new HashSet<>();

    private RecyclerView recyclerView;
    private AbsenceAdapter absenceAdapter;
    private List<AbsenceModel> absenceList = new ArrayList<>();

    private List<String> absenceDates = new ArrayList<>();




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

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid():null;

        if(userId == null){
            Toast.makeText(getContext(), "utilisateur non authentifie", Toast.LENGTH_SHORT).show();
            return;
        }
    loadAbsenceData(userId);

        recyclerView = binding.absenceRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        absenceAdapter = new AbsenceAdapter(absenceList);
        recyclerView.setAdapter(absenceAdapter);

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));  // 3 colonnes


    }

    private void loadAbsenceData(String userId) {
        db.collection("users").document(userId).collection("absences").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                int totalAbsenceCount = 0;
                int justifiedAbsenceCount = 0;

                absenceList.clear();  // Effacer les anciennes données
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

                            String matiere = document.getString("matiere");
                            Boolean verifier = document.getBoolean("verifier");
                            boolean isJustified = verifier != null && verifier;

                            absenceList.add(new AbsenceModel(date, matiere != null ? matiere : "Inconnu", isJustified));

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

                // Mettre à jour RecyclerView
                absenceAdapter.notifyDataSetChanged();

            } else {
                Toast.makeText(getContext(), "Échec de récupération des données", Toast.LENGTH_SHORT).show();
                Log.e("AbsenceData", "Erreur Firebase : ", task.getException());
            }
        });
    }
}