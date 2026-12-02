package edu.tasky;
import androidx.room.*;
import java.util.List;
@Dao
public interface TaskDao {
    @Insert long insert(TaskEntity task);
    @Query("SELECT * FROM tasks ORDER BY id DESC") List<TaskEntity> getAllTasks();
}
