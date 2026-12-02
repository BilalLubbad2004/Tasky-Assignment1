package edu.tasky;
import androidx.room.*;
@Entity(tableName="tasks")
public class TaskEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String title, location, status, photo;
}
