package com.tatasteel.tsfwatershed.watersheduserform;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Spinner;

import androidx.fragment.app.Fragment;

import com.tatasteel.tsfwatershed.R;

public class FarmerProfileFragment extends Fragment {
    public FarmerProfileFragment() {}
    Spinner spinnerProject, spinner_unit, spinner_state, year_baseline;
    Spinner spDistrict, spBlock, spPanchayat, spVillage, spProjectType;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_farmer_profile, container, false);
    }
}
