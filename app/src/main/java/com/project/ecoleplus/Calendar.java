package com.project.ecoleplus;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.project.ecoleplus.databinding.FragmentCalendarBinding;


public class Calendar extends Fragment  implements View.OnClickListener {
 FragmentCalendarBinding binding;


    private final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private int currentMonthIndex = 10; // Index for November
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=FragmentCalendarBinding.inflate(getLayoutInflater());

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

    }
}