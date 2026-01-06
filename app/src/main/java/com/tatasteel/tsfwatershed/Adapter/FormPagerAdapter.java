package com.tatasteel.tsfwatershed.Adapter;


import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.tatasteel.tsfwatershed.watersheduserform.FamilyMembersFragment;
import com.tatasteel.tsfwatershed.watersheduserform.FarmerProfileFragment;

public class FormPagerAdapter extends FragmentStateAdapter {

    public FormPagerAdapter(FragmentActivity fa) {
        super(fa);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch(position) {
            case 0: return new FarmerProfileFragment();
            case 1: return new FamilyMembersFragment();

            default: return new FarmerProfileFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2; // Number of steps
    }
}
