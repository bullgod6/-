package com.example.mytime;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class AdminFragment extends Fragment {

    private EditText etRoomName, etBuilding, etScheduleSubject;
    private Spinner spinnerDay, spinnerStart, spinnerEnd, spinnerFilterBuilding;
    private Button btnAddCombined, btnCancelEdit;
    private TextView tvTitle;
    private RecyclerView rvAdminList;
    private AdminRoomAdapter adapter;
    private AppDao appDao;

    private String[] days = {"월", "화", "수", "목", "금", "토", "일"};
    private String[] hours = {"09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00"};

    private Classroom editingRoom = null;
    private String selectedFilterBuilding = "전체";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin, container, false);

        appDao = AppDatabase.getInstance(getContext()).appDao();

        tvTitle = view.findViewById(R.id.tv_admin_title);
        etRoomName = view.findViewById(R.id.et_room_name);
        etBuilding = view.findViewById(R.id.et_building);
        etScheduleSubject = view.findViewById(R.id.et_schedule_subject);
        spinnerDay = view.findViewById(R.id.spinner_admin_day);
        spinnerStart = view.findViewById(R.id.spinner_admin_start);
        spinnerEnd = view.findViewById(R.id.spinner_admin_end);
        spinnerFilterBuilding = view.findViewById(R.id.spinner_admin_filter_building);
        btnAddCombined = view.findViewById(R.id.btn_add_room_combined);
        btnCancelEdit = view.findViewById(R.id.btn_cancel_edit);
        rvAdminList = view.findViewById(R.id.rv_admin_room_list);

        setupSpinners();
        setupAdminList();

        btnAddCombined.setOnClickListener(v -> {
            String roomName = etRoomName.getText().toString().trim();
            String building = etBuilding.getText().toString().trim();
            String subject = etScheduleSubject.getText().toString().trim();
            String start = spinnerStart.getSelectedItem().toString();
            String end = spinnerEnd.getSelectedItem().toString();
            String day = spinnerDay.getSelectedItem().toString();

            if (roomName.isEmpty() || building.isEmpty() || subject.isEmpty()) {
                Toast.makeText(getContext(), "모든 항목을 입력해주세요", Toast.LENGTH_SHORT).show();
                return;
            }
            if (start.compareTo(end) >= 0) {
                Toast.makeText(getContext(), "종료 시간은 시작 시간보다 늦어야 합니다", Toast.LENGTH_SHORT).show();
                return;
            }

            // 중복 시간 확인
            String currentRoomId = (editingRoom != null) ? editingRoom.getId() : "";
            if (hasOverlapSchedule(currentRoomId, day, start, end)) {
                Toast.makeText(getContext(), "해당 요일/시간에 이미 일정이 존재합니다", Toast.LENGTH_SHORT).show();
                return;
            }

            if (editingRoom == null) {
                // 신규 등록
                String roomId = UUID.randomUUID().toString().substring(0, 8);
                Classroom newRoom = new Classroom(roomId, roomName, building, 1, 40, true);
                appDao.insertClassroom(newRoom);
                appDao.insertSchedule(new Schedule(roomId, day, start, end, subject, "관리자", true));
                Toast.makeText(getContext(), "등록 완료", Toast.LENGTH_SHORT).show();
            } else {
                // 수정
                editingRoom = new Classroom(editingRoom.getId(), roomName, building, 1, 40, editingRoom.isAvailable());
                appDao.updateClassroom(editingRoom);
                
                // 일정도 수정 (기존 일정 삭제 후 신규 추가 방식으로 처리)
                appDao.deleteSchedulesByRoom(editingRoom.getId());
                appDao.insertSchedule(new Schedule(editingRoom.getId(), day, start, end, subject, "관리자", true));
                
                Toast.makeText(getContext(), "수정 완료", Toast.LENGTH_SHORT).show();
                exitEditMode();
            }

            clearFields();
            refreshList();
            updateFilterSpinner();
        });

        btnCancelEdit.setOnClickListener(v -> exitEditMode());

        return view;
    }

    private boolean hasOverlapSchedule(String roomId, String day, String start, String end) {
        List<Schedule> allSchedules = appDao.getSchedulesByDay(day);
        for (Schedule s : allSchedules) {
            // 다른 강의실의 일정은 무관 (현재 강의실의 일정 중복만 체크하거나,
            // 시스템 전체 중복을 막고 싶다면 roomId 체크 없이 비교)
            // 여기서는 요청하신 대로 '중복 시간 생성 불가'이므로 같은 요일/시간의 모든 일정을 체크합니다.
            if (!(s.getEndTime().compareTo(start) <= 0 || s.getStartTime().compareTo(end) >= 0)) {
                return true;
            }
        }
        return false;
    }

    private void setupSpinners() {
        ArrayAdapter<String> dAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, days);
        dAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDay.setAdapter(dAdapter);

        ArrayAdapter<String> tAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, hours);
        tAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStart.setAdapter(tAdapter);
        spinnerEnd.setAdapter(tAdapter);
        spinnerEnd.setSelection(1);

        updateFilterSpinner();
        spinnerFilterBuilding.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFilterBuilding = (String) parent.getItemAtPosition(position);
                refreshList();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateFilterSpinner() {
        List<String> buildings = new ArrayList<>();
        buildings.add("전체");
        buildings.addAll(appDao.getAllBuildings());
        ArrayAdapter<String> fAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, buildings);
        fAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterBuilding.setAdapter(fAdapter);
    }

    private void setupAdminList() {
        rvAdminList.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdminRoomAdapter(new ArrayList<>(), new AdminRoomAdapter.OnRoomActionListener() {
            @Override
            public void onDelete(Classroom classroom) {
                appDao.deleteClassroom(classroom);
                appDao.deleteSchedulesByRoom(classroom.getId());
                refreshList();
                updateFilterSpinner();
            }
            @Override
            public void onToggleStatus(Classroom classroom) {
                classroom.setAvailable(!classroom.isAvailable());
                appDao.updateClassroom(classroom);
                refreshList();
            }
            @Override
            public void onEdit(Classroom classroom) {
                enterEditMode(classroom);
            }
        });
        rvAdminList.setAdapter(adapter);
        refreshList();
    }

    private void enterEditMode(Classroom classroom) {
        editingRoom = classroom;
        tvTitle.setText("강의실 정보 수정 중...");
        etRoomName.setText(classroom.getName());
        etBuilding.setText(classroom.getBuilding());
        
        // 해당 강의실의 첫 번째 일정을 불러와서 세팅
        List<Schedule> schedules = appDao.getSchedulesByRoom(classroom.getId());
        if (!schedules.isEmpty()) {
            Schedule s = schedules.get(0);
            etScheduleSubject.setText(s.getSubject());
            spinnerDay.setSelection(Arrays.asList(days).indexOf(s.getDayOfWeek()));
            spinnerStart.setSelection(Arrays.asList(hours).indexOf(s.getStartTime()));
            spinnerEnd.setSelection(Arrays.asList(hours).indexOf(s.getEndTime()));
        }
        
        btnAddCombined.setText("수정 완료");
        btnCancelEdit.setVisibility(View.VISIBLE);
    }

    private void exitEditMode() {
        editingRoom = null;
        tvTitle.setText("강의실 및 일정 필수 등록");
        btnAddCombined.setText("등록하기");
        btnCancelEdit.setVisibility(View.GONE);
        clearFields();
    }

    private void refreshList() {
        List<Classroom> list = appDao.getAllClassrooms();
        if (!selectedFilterBuilding.equals("전체")) {
            list = list.stream()
                    .filter(r -> r.getBuilding().equals(selectedFilterBuilding))
                    .collect(Collectors.toList());
        }
        adapter.updateList(list);
    }

    private void clearFields() {
        etRoomName.setText("");
        etBuilding.setText("");
        etScheduleSubject.setText("");
        spinnerDay.setSelection(0);
        spinnerStart.setSelection(0);
        spinnerEnd.setSelection(1);
    }
}