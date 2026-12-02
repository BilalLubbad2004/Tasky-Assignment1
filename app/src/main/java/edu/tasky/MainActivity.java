package edu.tasky;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.*;
import java.util.*;
public class MainActivity extends Activity {
    private RecyclerView list;
    private TextView empty;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.tasks);
        list = findViewById(R.id.list);
        empty = findViewById(R.id.empty);
        list.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.add).setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));
    }
    @Override protected void onResume() {
        super.onResume();
        AppDatabase.worker.execute(() -> {
            List<TaskEntity> tasks = AppDatabase.get(this).taskDao().getAllTasks();
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                empty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                list.setAdapter(new TaskAdapter(tasks));
            });
        });
    }
    static class Card extends RecyclerView.ViewHolder {
        Card(View view) { super(view); }
    }
    static class TaskAdapter extends RecyclerView.Adapter<Card> {
        final List<TaskEntity> tasks;
        TaskAdapter(List<TaskEntity> tasks) { this.tasks = tasks; }
        public int getItemCount() { return tasks.size(); }
        public Card onCreateViewHolder(ViewGroup parent, int type) {
            return new Card(LayoutInflater.from(parent.getContext()).inflate(R.layout.task_row, parent, false));
        }
        public void onBindViewHolder(Card card, int index) {
            TaskEntity task = tasks.get(index);
            TextView title = card.itemView.findViewById(R.id.title);
            TextView details = card.itemView.findViewById(R.id.details);
            ImageView photo = card.itemView.findViewById(R.id.photo);
            title.setText(task.title);
            details.setText(task.location + "  •  " + task.status);
            photo.setImageURI(null);
            photo.setImageURI(android.net.Uri.fromFile(new java.io.File(card.itemView.getContext().getFilesDir(), task.photo)));
        }
    }
}
