package com.project.ecoleplus;

import android.graphics.Color;
import android.graphics.Typeface;
import android.nfc.Tag;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.project.ecoleplus.databinding.FragmentCalendarBinding;
import com.project.ecoleplus.services.Schedule;

import java.util.ArrayList;
import java.util.List;


public class Calendar extends Fragment  implements View.OnClickListener {
 FragmentCalendarBinding binding;
    private static final String TAG = "Fragment";
    private TableLayout tableLayout;
    private FirebaseFirestore db;
    private String studentId = "KE1wPcPNQMTJGKXPcXsZi48KALp2";
    Typeface myFont;


    private final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private int currentMonthIndex = 10; // Index for November
    private TextView previousSelectedDay = null;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=FragmentCalendarBinding.inflate(getLayoutInflater());
        Bundle args = getArguments();
        if (args != null) {
            String name = args.getString("name");
            String email = args.getString("email");
            String role = args.getString("role");

            Log.d(TAG,"my name is "+name);
        }

            updateMonthDisplay();

        binding.backButton.setOnClickListener(this);


        binding.forwardButton.setOnClickListener(this);
        db = FirebaseFirestore.getInstance();

        tableLayout = binding.itemTimetable.tableLayout;
        loadSchedule();


    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        return binding.getRoot();

    }

    private void updateMonthDisplay() {
        int prevIndex = (currentMonthIndex - 1 + months.length) % months.length;
        int nextIndex = (currentMonthIndex + 1) % months.length;

        binding.selectedMonth.setText(months[currentMonthIndex]);
        binding.previousMonth.setText(months[prevIndex]);
        binding.nextMonth.setText(months[nextIndex]);
        updateDaysDisplay();
    }

    private void updateDaysDisplay() {
        // Clear previous views from the container
        binding.daysContainer.removeAllViews();

        int year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        int daysInMonth = getDaysInMonth(currentMonthIndex, year);

        // Days of the week abbreviations
        String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

        for (int day = 1; day <= daysInMonth; day++) {
            // Create a new TextView for each day
            TextView dayTextView = new TextView(requireContext());

            // Set layout parameters for the TextView
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );

            int marginInDp = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 5, getResources().getDisplayMetrics());
            params.setMargins(marginInDp, 0, marginInDp, 0);
            dayTextView.setLayoutParams(params);

            // Set the day and abbreviation text
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.set(java.util.Calendar.YEAR, year);
            calendar.set(java.util.Calendar.MONTH, currentMonthIndex);
            calendar.set(java.util.Calendar.DAY_OF_MONTH, day);

            int dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK);
            String dayOfWeekAbbreviation = daysOfWeek[dayOfWeek - 1]; // Adjust because Calendar starts with Sunday = 1

            // Set the text to show day and day abbreviation
            dayTextView.setText("\n" + day + "\n" + dayOfWeekAbbreviation);
            dayTextView.setPadding(5, 10, 5, 5);
            dayTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            dayTextView.setTextSize(15);
             myFont = ResourcesCompat.getFont(getContext(), R.font.lexend_regular);
            dayTextView.setTypeface(myFont);


            // Set background drawable using ContextCompat
            dayTextView.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.day));

            // Handle click event for changing background color
            dayTextView.setOnClickListener(v -> {
                // Reset the background of the previously selected day
                if (previousSelectedDay != null) {
                    previousSelectedDay.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.day));
                    previousSelectedDay.setTextColor(Color.BLACK);
                }

                // Set the background of the clicked day to selected
                dayTextView.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.dayselected));
                dayTextView.setTextColor(Color.WHITE);

                // Update the previously selected day reference
                previousSelectedDay = dayTextView;
            });

            // Add the TextView to the container
            binding.daysContainer.addView(dayTextView);
        }
    }


    private int getDaysInMonth(int month, int year) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.MONTH, month);
        calendar.set(java.util.Calendar.YEAR, year);
        return calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
    }



    @Override
    public void onClick(View view) {
        if (view.getId()==R.id.backButton){
            currentMonthIndex = (currentMonthIndex - 1 + months.length) % months.length;
            updateMonthDisplay();
        }
        if (view.getId()==R.id.forwardButton){
            currentMonthIndex = (currentMonthIndex + 1) % months.length;
            updateMonthDisplay();
        }
        if (view instanceof TextView){

        }
    }
    private void loadSchedule() {
        DocumentReference studentRef = db.collection("users").document(studentId);
        studentRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // Retrieve the class reference from the student document
                DocumentReference classRef = documentSnapshot.getDocumentReference("class");

                // Check if the class reference exists
                if (classRef != null) {
                    Log.d(TAG, "Class reference found: " + classRef.getPath());

                    // Proceed to retrieve the schedules for this class
                    CollectionReference schedulesRef = classRef.collection("schedules");
                    schedulesRef.get().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            int i=1;
                            for (QueryDocumentSnapshot scheduleDoc : task.getResult()) {

                                String startTime = scheduleDoc.getString("startTime");
                                String endTime = scheduleDoc.getString("endTime");
                                String subject = scheduleDoc.getString("subject");

                                addScheduleRow(i, startTime, endTime, subject);

                                i++;
                            }
                        } else {
                            Log.d(TAG, "Error getting schedules: ", task.getException());
                        }
                    });
                } else {
                    // If class reference is null
                    Log.d(TAG, "Class reference is null for student: " + studentId);
                }
            } else {
                Log.d(TAG, "Student document does not exist for studentId: " + studentId);
            }
        }).addOnFailureListener(e -> Log.d(TAG, "Error getting student class: ", e));
    }


    private void addScheduleRow(int i, String startTime, String endTime, String subject) {
        Log.d(TAG, "Adding schedule row: " + i + " " + startTime + " " + endTime + " " + subject);

        // Get the screen density
        float density = getContext().getResources().getDisplayMetrics().density;

        // Convert dp to px
        int padding = (int) (10 * density);  // 10dp padding

        // Create a new TableRow
        TableRow row = new TableRow(getContext());

        // Set background to match XML style
        row.setBackgroundResource(R.drawable.cell_background); // Assuming you have cell_background drawable defined
        row.setPadding(padding, padding, padding, padding);  // Apply padding in dp

        // Create the first TextView for "Lesson"
        TextView lessonTextView = new TextView(getContext());
        lessonTextView.setText("Lesson " + i);
        lessonTextView.setTypeface(null, Typeface.BOLD); // Make the text bold
        TableRow.LayoutParams lessonParams = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f); // Using weight to distribute space
        lessonTextView.setLayoutParams(lessonParams);
        lessonTextView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START); // Align text to the start (left)
        lessonTextView.setGravity(Gravity.CENTER_VERTICAL); // Center vertically
        row.addView(lessonTextView);

        // Create the second TextView for start and end time
        TextView timeTextView = new TextView(getContext());
        timeTextView.setText(startTime + "\n - " + endTime);
        timeTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER); // Align the text to the center
        TableRow.LayoutParams timeParams = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f); // Using weight to distribute space
        timeTextView.setLayoutParams(timeParams);
        timeTextView.setGravity(Gravity.CENTER); // Align text to the center
        row.addView(timeTextView);

        // Create the third TextView for subject
        TextView subjectTextView = new TextView(getContext());
        subjectTextView.setText(subject);
        subjectTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER); // Align the text to the center
        TableRow.LayoutParams subjectParams = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f); // Using weight to distribute space
        subjectTextView.setLayoutParams(subjectParams);
        subjectTextView.setGravity(Gravity.CENTER); // Align text to the center
        row.addView(subjectTextView);

        // Create the fourth TextView for the room number (you can customize this part as needed)
        TextView roomTextView = new TextView(getContext());
        roomTextView.setText("895");  // Example room number, you can modify this logic
        roomTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER); // Align the text to the center
        TableRow.LayoutParams roomParams = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f); // Using weight to distribute space
        roomTextView.setLayoutParams(roomParams);
        roomTextView.setGravity(Gravity.CENTER); // Align text to the center
        row.addView(roomTextView);

        // Add the row to the TableLayout
        tableLayout.addView(row);
    }








}


