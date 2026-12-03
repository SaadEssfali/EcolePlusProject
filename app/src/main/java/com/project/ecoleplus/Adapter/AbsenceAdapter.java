package com.project.ecoleplus.Adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.project.ecoleplus.R;
import com.project.ecoleplus.databinding.ItemAbsenceBinding;
import com.project.ecoleplus.services.AbsenceModel;

import java.util.List;

public class AbsenceAdapter extends RecyclerView.Adapter<AbsenceAdapter.AbsenceViewHolder> {

    ItemAbsenceBinding binding;

    private final List<AbsenceModel> absences ;

    public AbsenceAdapter(List<AbsenceModel> absences) {
        this.absences = absences;
    }

    @NonNull
    @Override
    public AbsenceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        binding = ItemAbsenceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new AbsenceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AbsenceViewHolder holder, int position) {
        AbsenceModel absence = absences.get(position);
        holder.binding.absenceDate.setText(absence.getDate());
        holder.binding.absenceMatiere.setText(absence.getMatiere());
        holder.binding.absenceJustifie.setText(absence.isJustifie() ? "Justifiée" : "Injustifié");
        holder.binding.absenceJustifie.setChipBackgroundColor(
                ColorStateList.valueOf(
                        ContextCompat.getColor(
                                holder.itemView.getContext(),
                                absence.isJustifie() ? R.color.green : R.color.red
                        )
                )
        );    }

    @Override
    public int getItemCount() {
        return absences.size();
    }

    public class AbsenceViewHolder extends RecyclerView.ViewHolder {
        private final ItemAbsenceBinding binding ;
        public AbsenceViewHolder(@NonNull ItemAbsenceBinding binding) {
            super(binding.getRoot());
            this.binding = binding ;
        }
    }
}
