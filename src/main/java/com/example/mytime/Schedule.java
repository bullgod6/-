package com.example.mytime;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "schedules")
public class Schedule {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String roomId;    // Classroom의 id와 연결
    private String dayOfWeek; // 요일 (월~금)
    private String startTime; // 시작 시간 (09:00)
    private String endTime;   // 종료 시간 (10:30)
    private String subject;   // 과목명 또는 행사명
    private String professor; // 담당자
    private boolean isTemporary; // 보강/행사 등 비정기 일정 여부

    public Schedule(String roomId, String dayOfWeek, String startTime, String endTime, String subject, String professor, boolean isTemporary) {
        this.roomId = roomId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.subject = subject;
        this.professor = professor;
        this.isTemporary = isTemporary;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRoomId() { return roomId; }
    public String getDayOfWeek() { return dayOfWeek; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getSubject() { return subject; }
    public String getProfessor() { return professor; }
    public boolean isTemporary() { return isTemporary; }
}