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
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SearchFragment extends Fragment {

    private Spinner spinnerBuilding, spinnerPeriod;
    private SearchView searchView;
    private RecyclerView rvRoomList;
    private ClassroomAdapter adapter;
    private List<Classroom> allClassrooms;
    private AppDao appDao;

    private String selectedBuilding = "전체";
    private String selectedPeriod = "전체";

    private String[] periods = {
            "전체",
            "1교시 (09:00~10:00)", "2교시 (10:00~11:00)", "3교시 (11:00~12:00)",
            "4교시 (12:00~13:00)", "5교시 (13:00~14:00)", "6교시 (14:00~15:00)",
            "7교시 (15:00~16:00)", "8교시 (16:00~17:00)", "9교시 (17:00~18:00)"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        appDao = AppDatabase.getInstance(getContext()).appDao();
        
        spinnerBuilding = view.findViewById(R.id.spinner_search_building);
        spinnerPeriod = view.findViewById(R.id.spinner_search_period);
        searchView = view.findViewById(R.id.search_view);
        rvRoomList = view.findViewById(R.id.rv_room_list);

        setupSpinners();
        setupRecyclerView();
        setupEvents();

        return view;
    }

    private void setupSpinners() {
        List<String> buildings = new ArrayList<>();
        buildings.add("전체");
        buildings.addAll(appDao.getAllBuildings());
        ArrayAdapter<String> bAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, buildings);
        bAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBuilding.setAdapter(bAdapter);

        ArrayAdapter<String> pAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, periods);
        pAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriod.setAdapter(pAdapter);
    }

    private void setupRecyclerView() {
        refreshData();
    }
    
    private void refreshData() {
        allClassrooms = appDao.getAllClassrooms();
        if (adapter == null) {
            adapter = new ClassroomAdapter(new ArrayList<>(allClassrooms));
            rvRoomList.setLayoutManager(new LinearLayoutManager(getContext()));
            rvRoomList.setAdapter(adapter);
        } else {
            applyFilters();
        }
    }

    private void setupEvents() {
        spinnerBuilding.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedBuilding = (String) parent.getItemAtPosition(position);
                applyFilters();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerPeriod.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPeriod = (String) parent.getItemAtPosition(position);
                applyFilters();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { applyFilters(); return false; }
            @Override public boolean onQueryTextChange(String newText) { applyFilters(); return false; }
        });
    }

    private void applyFilters() {
        String query = searchView.getQuery().toString().toLowerCase();
        allClassrooms = appDao.getAllClassrooms();

        List<Classroom> filteredList = allClassrooms.stream()
                .filter(room -> selectedBuilding.equals("전체") || room.getBuilding().equals(selectedBuilding))
                .filter(room -> room.getName().toLowerCase().contains(query))
                .filter(room -> {
                    if (selectedPeriod.equals("전체")) return true;
                    // 선택된 교시에 일정이 있는지 확인
                    return !hasScheduleAtPeriod(room.getId(), selectedPeriod);
                })
                .collect(Collectors.toList());

        adapter.updateList(filteredList);
    }

    private boolean hasScheduleAtPeriod(String roomId, String periodStr) {
        // "1교시 (09:00~10:00)" -> "09:00", "10:00" 추출
        try {
            String timePart = periodStr.substring(periodStr.indexOf("(") + 1, periodStr.indexOf(")"));
            String[] times = timePart.split("~");
            String pStart = times[0];
            String pEnd = times[1];

            List<Schedule> schedules = appDao.getSchedulesByRoom(roomId);
            for (Schedule s : schedules) {
                // 시간 중첩 확인 (간단한 문자열 비교)
                if (!(s.getEndTime().compareTo(pStart) <= 0 || s.getStartTime().compareTo(pEnd) >= 0)) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
        setupSpinners(); // 건물 목록 갱신을 위해 추가
    }
}