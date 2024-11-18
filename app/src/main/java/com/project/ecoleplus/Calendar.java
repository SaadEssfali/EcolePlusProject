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
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.project.ecoleplus.databinding.FragmentCalendarBinding;


public class Calendar extends Fragment  implements View.OnClickListener {
 FragmentCalendarBinding binding;
    private static final String TAG = "Fragment";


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
            Typeface myFont = ResourcesCompat.getFont(getContext(), R.font.lexend_regular);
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
}