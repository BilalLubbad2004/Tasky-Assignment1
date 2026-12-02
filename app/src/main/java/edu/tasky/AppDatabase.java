package edu.tasky;
import android.content.Context;
import androidx.room.*;
import java.util.concurrent.*;
@Database(entities={TaskEntity.class}, version=1, exportSchema=false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract TaskDao taskDao();
    static final ExecutorService worker = Executors.newSingleThreadExecutor();
    private static AppDatabase instance;
    static synchronized AppDatabase get(Context context) {
        if (instance == null) instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "tasks.db").build();
        return instance;
    }
}
