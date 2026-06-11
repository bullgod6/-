package com.example.mytime;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AppDao {
    // 강의실 관련
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertClassroom(Classroom classroom);

    @Query("SELECT * FROM classrooms")
    List<Classroom> getAllClassrooms();

    @Update
    void updateClassroom(Classroom classroom);

    @Delete
    void deleteClassroom(Classroom classroom);

    @Query("SELECT DISTINCT building FROM classrooms")
    List<String> getAllBuildings();

    // 시간표 관련
    @Insert
    void insertSchedule(Schedule schedule);

    @Update
    void updateSchedule(Schedule schedule);

    @Delete
    void deleteSchedule(Schedule schedule);

    @Query("DELETE FROM schedules WHERE roomId = :roomId")
    void deleteSchedulesByRoom(String roomId);

    @Query("SELECT * FROM schedules WHERE roomId IN (SELECT id FROM classrooms WHERE building = :building) AND dayOfWeek = :day")
    List<Schedule> getSchedulesByBuildingAndDay(String building, String day);

    @Query("SELECT * FROM schedules WHERE roomId = :roomId")
    List<Schedule> getSchedulesByRoom(String roomId);

    @Query("SELECT * FROM schedules WHERE dayOfWeek = :day")
    List<Schedule> getSchedulesByDay(String day);
}