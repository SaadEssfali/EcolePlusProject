package com.project.ecoleplus;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.project.ecoleplus.databinding.FragmentCalendarBinding;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Calendar extends Fragment implements View.OnClickListener {

    FragmentCalendarBinding binding;
    private static final String TAG = "Fragment";
    private TableLayout tableLayout;
    private FirebaseFirestore db;
    private String studentId ;
    private Typeface myFont;

    private final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private int currentMonthIndex = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH);

    private TextView previousSelectedDay = null;
    private DocumentReference schoolRef;
    private DocumentReference classRef;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = FragmentCalendarBinding.inflate(getLayoutInflater());
        Bundle args = getArguments();
        if (args != null) {
            String name = args.getString("name");
            String email = args.getString("email");
            String role = args.getString("role");
            studentId=args.getString("userID");

            Log.d(TAG, "my name is " + name);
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

        // Days of the week full names and abbreviations
        String[] daysOfWeekFull = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        String[] daysOfWeekAbbrev = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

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
            String fullDayName = daysOfWeekFull[dayOfWeek - 1]; // Full day name
            String dayOfWeekAbbreviation = daysOfWeekAbbrev[dayOfWeek - 1]; // Abbreviation

            // Combine full day name and abbreviation (e.g., "Monday (Mon)")
            String dayText =  dayOfWeekAbbreviation ;

            // Set the text for the day
            dayTextView.setText("\n" + day + "\n" + dayText);
            dayTextView.setPadding(5, 10, 5, 5);
            dayTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            dayTextView.setTextSize(15);
            myFont = ResourcesCompat.getFont(getContext(), R.font.lexend_regular);
            dayTextView.setTypeface(myFont);

            // Set background drawable using ContextCompat
            dayTextView.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.day));

            // Assign tag to identify the day clicked
            dayTextView.setTag(fullDayName); // Tag set to full day name (e.g., "Monday")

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

                // Get selected day from tag
                String selectedDay = (String) dayTextView.getTag();
                Log.d(TAG, "Selected day: " + selectedDay);

                // Check if schoolRef and classRef are non-null before using them
                if (schoolRef != null && classRef != null) {
                    loadScheduleForDay(selectedDay, schoolRef.getId(), classRef.getId()); // Now schoolRef and classRef are available
                } else {
                    Log.e(TAG, "Error: schoolRef or classRef is null. Cannot load schedule for the day.");
                }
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
        if (view.getId() == R.id.backButton) {
            currentMonthIndex = (currentMonthIndex - 1 + months.length) % months.length;
            updateMonthDisplay();
        }
        if (view.getId() == R.id.forwardButton) {
            currentMonthIndex = (currentMonthIndex + 1) % months.length;
            updateMonthDisplay();
        }
    }

    private void loadSchedule() {
        // Get the student document reference
        DocumentReference studentRef = db.collection("users").document(studentId);
        studentRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // Retrieve the class reference from the student document
                classRef = documentSnapshot.getDocumentReference("class");
                schoolRef = documentSnapshot.getDocumentReference("school");

                Log.d(TAG, "classRef: " + classRef);  // Log classRef to confirm
                Log.d(TAG, "schoolRef: " + schoolRef);  // Log schoolRef to confirm

                // Check if class and school references exist
                if (classRef != null && schoolRef != null) {
                    Log.d(TAG, "Class reference found: " + classRef.getPath());
                    Log.d(TAG, "School reference found: " + schoolRef.getPath());


                    String dayName = java.util.Calendar.getInstance().getDisplayName(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.LONG, Locale.getDefault());

                    // Proceed to retrieve the schedule for this class
                    loadScheduleForDay(dayName, schoolRef.getId(), classRef.getId());
                } else {
                    Log.d(TAG, "Class or school reference is null for student: " + studentId);
                }
            } else {
                Log.d(TAG, "Student document does not exist for studentId: " + studentId);
            }
        }).addOnFailureListener(e -> Log.d(TAG, "Error getting student class or school: ", e));
    }



    private void loadScheduleForDay(String selectedDay, String schoolId, String classId) {
        Log.d(TAG, "Loading schedule for day: " + selectedDay);

        // Clear previous rows first
        clearOldRows();
        binding.itemTimetable.daysofit.setText(selectedDay);

        // Get the Firestore reference for the selected day's schedule
        DocumentReference dayRef = db.collection("schools")
                .document(schoolId)
                .collection("classes")
                .document(classId)
                .collection("schedules")
                .document(selectedDay);

        // Log the Firestore path to verify
        Log.d(TAG, "Querying Firestore path: " + dayRef.getPath());

        // Query the Firestore document for the day's schedule
        dayRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // Retrieve all lessons for the selected day (e.g., lesson1, lesson2)
                Map<String, Object> lessons = (Map<String, Object>) documentSnapshot.getData();

                if (lessons != null && !lessons.isEmpty()) {
                    // Iterate over all lessons and add the new ones to the table
                    int lessonCount = 0;
                    for (Map.Entry<String, Object> entry : lessons.entrySet()) {
                        if (lessonCount >= 2) break; // Stop after adding 2 lessons

                        String lessonName = entry.getKey(); // e.g., "lesson1", "lesson2"
                        Map<String, Object> lessonData = (Map<String, Object>) entry.getValue();

                        // Extract the schedule data for this lesson
                        String startTime = (String) lessonData.get("startTime");
                        String endTime = (String) lessonData.get("endTime");
                        String subject = (String) lessonData.get("subject");
                        String room = (String) lessonData.get("room"); // Assuming room is also available

                        // Log the schedule data (for debugging purposes)
                        Log.d(TAG, "Schedule for " + selectedDay + " - " + lessonName + ": " + startTime + " - " + endTime + " | " + subject);

                        // Add the row to the schedule table
                        addScheduleRow(lessonName, startTime, endTime, subject,room);

                        lessonCount++;
                    }
                } else {
                    Log.d(TAG, "No schedule found for day: " + selectedDay);
                }
            } else {
                Log.d(TAG, "No document found for day: " + selectedDay);
            }
        }).addOnFailureListener(e -> Log.d(TAG, "Error loading schedule for day: ", e));
    }


    private void clearOldRows() {
        int childCount = tableLayout.getChildCount();
        // If there are more than 2 rows, remove the oldest ones
        if (childCount > 2) {
            for (int i = 2; i < childCount; i++) {
                tableLayout.removeViewAt(2); // Always remove the view at index 2, effectively keeping the first two rows
            }
        }
    }

    private void addScheduleRow(String lesson, String startTime, String endTime, String subject,String room) {
        Log.d(TAG, "Adding schedule row: " + lesson + " " + startTime + " " + endTime + " " + subject);

        // Create a new TableRow to hold the row content
        TableRow row = new TableRow(getContext());

        // Set background and padding for the row (same as the header row)
        row.setBackgroundResource(R.drawable.cell_background); // Ensure your drawable exists
        int padding = (int) (10 * getContext().getResources().getDisplayMetrics().density);  // 10dp padding
        row.setPadding(padding, padding, padding, padding);

        // Create and set TextView for "Lesson"
        TextView lessonTextView = new TextView(getContext());
        lessonTextView.setText(lesson != null ? lesson : "No lesson available");
        lessonTextView.setTypeface(null, Typeface.BOLD); // Bold text style
        TableRow.LayoutParams lessonParams = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f); // Weight ensures it stretches to fill the space
        lessonTextView.setLayoutParams(lessonParams);
        row.addView(lessonTextView);

        // Create and set TextView for Time (startTime - endTime)
        TextView timeTextView = new TextView(getContext());
        timeTextView.setText((startTime != null ? startTime : "N/A") + "\n - " + (endTime != null ? endTime : "N/A"));
        timeTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        TableRow.LayoutParams timeParams = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f); // Same weight for uniform distribution
        timeTextView.setLayoutParams(timeParams);
        row.addView(timeTextView);

        // Create and set TextView for Subject
        TextView subjectTextView = new TextView(getContext());
        subjectTextView.setText(subject != null ? subject : "No Subject");
        subjectTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER); // Center the text
        TableRow.LayoutParams subjectParams = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f); // Same weight for uniform distribution
        subjectTextView.setLayoutParams(subjectParams);
        row.addView(subjectTextView);

        // Create and set TextView for the room (Example: room number)
        TextView roomTextView = new TextView(getContext());
        roomTextView.setText(room);  // Use the room number from Firestore
        roomTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER); // Center the text
        TableRow.LayoutParams roomParams = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f); // Same weight for uniform distribution
        roomTextView.setLayoutParams(roomParams);
        row.addView(roomTextView);

        // Finally, add the row to the TableLayout
        tableLayout.addView(row);  // tableLayout is your reference to the TableLayout in XML
    }





}
