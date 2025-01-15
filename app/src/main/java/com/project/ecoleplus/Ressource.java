package com.project.ecoleplus;

import static android.content.ContentValues.TAG;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.project.ecoleplus.databinding.FragmentRessourceBinding;

import java.util.HashMap;
import java.util.Map;


public class Ressource extends Fragment {
     FragmentRessourceBinding binding;


     private TableLayout tableNotes;
    private FirebaseFirestore db ;
    private FirebaseAuth auth ;

    @NonNull
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentRessourceBinding.inflate(inflater , container , false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view , savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        if (userId == null) {
            Toast.makeText(getContext(), "Utilisateur non authentifié", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d(TAG, "Utilisateur authentifié avec ID : " + userId);



        // Bouton pour Semestre 1
        binding.btnSemestre1.setOnClickListener(v -> {
            Log.d(TAG, "Bouton Semestre 1 cliqué");
            afficherNotes(userId, "Notes-s1");
        });

        // Bouton pour Semestre 2
        binding.btnSemestre2.setOnClickListener(v -> {
            Log.d(TAG, "Bouton Semestre 2 cliqué");
            afficherNotes(userId, "Notes-s2");
        });

    }

    private void afficherNotes(String userId, String semestre) {
        Log.d(TAG, "Affichage des notes pour le semestre : " + semestre);
        binding.tableNotes.removeAllViews(); // Nettoyer le tableau

        // Ajout d'une ligne d'en-tête au tableau
        TableRow headerRow = new TableRow(getContext());
        headerRow.addView(createTextView("Matière"));
        headerRow.addView(createTextView("Note"));
        binding.tableNotes.addView(headerRow);

        db.collection("users").document(userId).collection(semestre)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Récupération des champs "matiere" et "note"
                            String matiere = document.getString("Matiere");
                            Number note = document.getDouble("Note");

                            if (matiere != null && note != null) {
                                Log.d(TAG, "Matière: " + matiere + ", Note: " + note);
                                afficherLigneTableau(matiere, note.doubleValue());
                            } else {
                                Log.w(TAG, "Champs manquants dans le document : " + document.getId());
                            }
                        }

                        if (task.getResult().isEmpty()) {
                            Toast.makeText(getContext(), "Aucune note disponible pour " + semestre, Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "Erreur lors de la récupération des notes", task.getException());
                    }
                });
    }

    private void afficherLigneTableau(String matiere, double note) {
        TableRow row = new TableRow(getContext());
        row.addView(createTextView(matiere));
        row.addView(createTextView(String.valueOf(note)));
        binding.tableNotes.addView(row);
    }





    private TextView createTextView(String text) {
        TextView textView = new TextView(getContext());
        textView.setText(text);
        textView.setPadding(16, 16, 16, 16);
        return textView;
    }

}