package com.example.eventplanner.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.eventplanner.R;
import com.example.eventplanner.MainActivity;
import com.example.eventplanner.AdsAdapter;
import com.example.eventplanner.EventsAdapter;
import java.util.ArrayList;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    private EventsAdapter adapter;
    private java.util.List<com.example.eventplanner.Event> allEvents;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewPager2 for ads
        androidx.viewpager2.widget.ViewPager2 adsViewPager = view.findViewById(R.id.adsViewPager);
        ArrayList<Integer> adImages = new ArrayList<>();

        // Add images with proper resource handling
        int img1 = getResources().getIdentifier("_1", "drawable", requireContext().getPackageName());
        int img2 = getResources().getIdentifier("_2", "drawable", requireContext().getPackageName());
        int img3 = getResources().getIdentifier("_3", "drawable", requireContext().getPackageName());
        int img4 = getResources().getIdentifier("_4", "drawable", requireContext().getPackageName());
        int img5 = getResources().getIdentifier("_5", "drawable", requireContext().getPackageName());

        if (img1 != 0)
            adImages.add(img1);
        if (img2 != 0)
            adImages.add(img2);
        if (img3 != 0)
            adImages.add(img3);
        if (img4 != 0)
            adImages.add(img4);
        if (img5 != 0)
            adImages.add(img5);

        if (!adImages.isEmpty()) {
            AdsAdapter adsAdapter = new AdsAdapter(requireContext(), adImages);
            adsViewPager.setAdapter(adsAdapter);
        }

        // Initialize RecyclerView for events
        RecyclerView recyclerView = view.findViewById(R.id.eventsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        MainActivity activity = (MainActivity) requireActivity();
        allEvents = new ArrayList<>(activity.events); // Copy for filtering
        adapter = new EventsAdapter(requireContext(), allEvents, false);
        recyclerView.setAdapter(adapter);

        // Search and Sort
        androidx.appcompat.widget.SearchView searchView = view.findViewById(R.id.searchView);
        android.widget.Spinner sortSpinner = view.findViewById(R.id.sortSpinner);

        android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, new String[] { "Name", "Date" });
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(spinnerAdapter);

        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query, sortSpinner.getSelectedItemPosition());
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText, sortSpinner.getSelectedItemPosition());
                return true;
            }
        });

        sortSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                filter(searchView.getQuery().toString(), position);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void filter(String text, int sortOption) {
        java.util.List<com.example.eventplanner.Event> filteredList = new ArrayList<>();
        for (com.example.eventplanner.Event item : allEvents) {
            if (item.getName().toLowerCase().contains(text.toLowerCase()) ||
                    item.getLocation().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }

        if (sortOption == 0) { // Name
            java.util.Collections.sort(filteredList, (o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()));
        } else { // Date
            java.util.Collections.sort(filteredList, (o1, o2) -> o1.getDate().compareToIgnoreCase(o2.getDate()));
        }

        adapter.setEvents(filteredList);
    }
}