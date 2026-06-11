package com.example.mytime;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class TimetableFragment extends Fragment {

    private Spinner spinnerBuilding;
    private TabLayout tabLayout;
    private RecyclerView rvSchedule;
    private ScheduleAdapter adapter;
    private AppDao appDao;
    
    private String[] days = {"월", "화", "수", "목", "금"};
    private String selectedBuilding = "";
    private String selectedDay = "월";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timetable, container, false);

        appDao = AppDatabase.getInstance(getContext()).appDao();
        spinnerBuilding = view.findViewById(R.id.spinner_building);
        tabLayout = view.findViewById(R.id.tab_layout_days);
        rvSchedule = view.findViewById(R.id.rv_schedule_list);

        rvSchedule.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ScheduleAdapter(new ArrayList<>());
        rvSchedule.setAdapter(adapter);

        setupBuildingSpinner();
        
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedDay = days[tab.getPosition()];
                loadSchedules();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        return view;
    }

    private void setupBuildingSpinner() {
        List<String> buildings = appDao.getAllBuildings();
        if (buildings.isEmpty()) {
            buildings.add("정보공학관");
            buildings.add("미래관");
        }
        
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(getContext(), 
                android.R.layout.simple_spinner_item, buildings);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBuilding.setAdapter(spinnerAdapter);

        spinnerBuilding.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedBuilding = (String) parent.getItemAtPosition(position);
                loadSchedules();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadSchedules() {
        if (selectedBuilding.isEmpty()) return;
        
        List<Schedule> list = appDao.getSchedulesByBuildingAndDay(selectedBuilding, selectedDay);
        adapter.updateList(list);
    }
}