package com.example.mytime;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Classroom.class, Schedule.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract AppDao appDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "my_time_db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // 테스트 편의를 위해 허용 (실제 앱에선 비동기 권장)
                    .build();
        }
        return instance;
    }
}