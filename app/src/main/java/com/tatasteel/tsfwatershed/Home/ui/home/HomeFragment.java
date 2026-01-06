package com.tatasteel.tsfwatershed.Home.ui.home;

import static androidx.core.app.ActivityCompat.finishAffinity;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tatasteel.tsfwatershed.Adapter.GridAdapter;
import com.tatasteel.tsfwatershed.Postlabel.Addpostlabelbenf;
import com.tatasteel.tsfwatershed.Postlabel.Listofpostlabelbenf;
import com.tatasteel.tsfwatershed.Prelabeltsf.Listofuploadedbenf;
import com.tatasteel.tsfwatershed.R;
import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.Uploadbenfdetail;
import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.ViewOfflineCollectedDataActivity;

import com.tatasteel.tsfwatershed.Viewanduploaddatawatersheduser.Viewaddmemberdetialwithagridetilas;
import com.tatasteel.tsfwatershed.databinding.FragmentHomeBinding;
import com.tatasteel.tsfwatershed.watersheduserform.Addfielddatacollectionbyemployee;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;


    // Placeholder if you plan to use a slider later
    // private Slider slider;
    // private int[] sliderImages = {}; // Not used now, safe to remove

    private int[] gridIcons = {
            R.drawable.jobapplication,
            R.drawable.field,
            R.drawable.sync,
            R.drawable.pre_measurements,
            R.drawable.post_measurements,
            R.drawable.closebutton,
    };

    private String[] gridLabels = {
            "Add WHS Baseline",
            "Add WHS Agri Baseline",
            "Sync",
            "Add WHS Prelevel Measurements",
            "Add WHS Postlevel Measurements",
            "Close",

    };

    private FragmentHomeBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        recyclerView = root.findViewById(R.id.recyclerView);

        // Set up a 3-column grid layout
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(new GridAdapter(getContext(), gridIcons, gridLabels));

        GridAdapter adapter = new GridAdapter(getContext(), gridIcons, gridLabels);
        adapter.setOnItemClickListener(position -> {
            // Handle click based on position
            switch (position) {
                case 0:
                    // Open Add Users
                    Intent intent = new Intent(getActivity(), Addfielddatacollectionbyemployee.class);
                    startActivity(intent);
                    break;
                case 1:
                    // Sync
                    Intent intentview = new Intent(getActivity(), Viewaddmemberdetialwithagridetilas.class);
                    startActivity(intentview);
                    break;
                case 2:
                    // Sync
                    Intent intentupload = new Intent(getActivity(), Uploadbenfdetail.class);
                    startActivity(intentupload);
//                    if (!isInternetAvailable(getActivity())) {
//
//                        Intent intentupload = new Intent(getActivity(), Uploadbenfdetail.class);
//                        startActivity(intentupload);
//
//                    }

                    break;
                case 3:
                    // Pre-Measurement
                    Intent intentPreMeasurement = new Intent(getActivity(), Listofuploadedbenf.class);
                    startActivity(intentPreMeasurement);



                    break;
                case 4:
                    // POST-Measurement
                   Intent intentPostMeasurement = new Intent(getActivity(), Listofpostlabelbenf.class);
                   startActivity(intentPostMeasurement);

//                    Intent intentPostMeasurement = new Intent(getActivity(), Addpostlabelbenf.class);
//                    startActivity(intentPostMeasurement);


                    break;
                case 5:
                    if (getActivity() != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                            getActivity().finishAffinity();
                        } else {
                            getActivity().finish();
                        }
                    }
                    break;
            }
        });
        recyclerView.setAdapter(adapter);

        return root;


    }

    public boolean isInternetAvailable(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;

            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();

        } catch (Exception e) {
            return false;
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
