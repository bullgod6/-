package com.example.mytime;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "classrooms")
public class Classroom {
    @PrimaryKey
    @NonNull
    private String id; // 강의실 명을 ID로 사용하거나 자동 생성
    private String name;
    private String building;
    private int floor;
    private int capacity;
    private boolean isAvailable; // 현재 이용 가능 태그용

    public Classroom(@NonNull String id, String name, String building, int floor, int capacity, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.building = building;
        this.floor = floor;
        this.capacity = capacity;
        this.isAvailable = isAvailable;
    }

    @NonNull
    public String getId() { return id; }
    public String getName() { return name; }
    public String getBuilding() { return building; }
    public int getFloor() { return floor; }
    public int getCapacity() { return capacity; }
    public String getInfo() { return building + " " + name + " (" + capacity + "명 수용)"; }
    public boolean isAvailable() { return isAvailable; }

    public void setAvailable(boolean available) { isAvailable = available; }
}