package com.tatasteel.tsfwatershed.watersheduserform;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.tatasteel.tsfwatershed.R;

public class FamilyMembersFragment extends Fragment {
    public FamilyMembersFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_family_members, container, false);
    }
}
