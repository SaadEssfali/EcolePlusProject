package com.project.ecoleplus;

import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.project.ecoleplus.databinding.FragmentHomeBinding;
import com.project.ecoleplus.services.Announcement;

import java.util.ArrayList;
import java.util.List;


public class Home extends Fragment {

    private FragmentHomeBinding binding;
    private FirebaseFirestore db;
    private static final String SCHOOL_ID = "schoolId1";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        fetchAnnouncements();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void fetchAnnouncements() {
        db.collection("schools")
                .document(SCHOOL_ID)
                .collection("announcements")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Announcement> announcements = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String titre = document.getString("titre");
                        String text = document.getString("text");
                        announcements.add(new Announcement(titre, text));
                    }
                    updateUI(announcements);
                })
                .addOnFailureListener(e -> {
                    if (getActivity() != null && binding != null) {
                        // Handle error - maybe show a message to user
                    }
                });
    }

    private void updateUI(List<Announcement> announcements) {
        if (binding == null) return;

        if (announcements.isEmpty()) {
            createAnnouncementCard("No Announcements", "Check back later for updates");
            return;
        }

        // Clear existing cards
        binding.announcementsContainer.removeAllViews();

        // Create a card for each announcement
        for (Announcement announcement : announcements) {
            createAnnouncementCard(announcement.getTitre(), announcement.getText());
        }
    }

    private void createAnnouncementCard(String title, String details) {
        if (getContext() == null || binding == null) return;

        // Create CardView
        CardView card = new CardView(getContext());
        CardView.LayoutParams cardParams = new CardView.LayoutParams(
                CardView.LayoutParams.MATCH_PARENT,
                CardView.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 32);
        card.setLayoutParams(cardParams);
        card.setRadius(48);
        card.setCardElevation(24);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout content = new LinearLayout(getContext());
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        content.setLayoutParams(contentParams);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);

        TextView titleView = new TextView(getContext());
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleView.setLayoutParams(titleParams);
        titleView.setText(title);
        titleView.setTextSize(20);
        titleView.setTextColor(0xFF333333);
        titleView.setTypeface(titleView.getTypeface(), android.graphics.Typeface.BOLD);

        TextView detailsView = new TextView(getContext());
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        detailsParams.topMargin = (int) (10 * getResources().getDisplayMetrics().density);
        detailsView.setLayoutParams(detailsParams);
        detailsView.setText(details);
        detailsView.setTextSize(16);
        detailsView.setTextColor(0xFF666666);
        detailsView.setMaxLines(3);
        detailsView.setEllipsize(android.text.TextUtils.TruncateAt.END);

        content.addView(titleView);
        content.addView(detailsView);
        card.addView(content);

        binding.announcementsContainer.addView(card);
    }
}