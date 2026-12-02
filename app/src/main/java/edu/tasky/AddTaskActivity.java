package edu.tasky;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Bitmap;
import android.widget.*;
import java.io.*;
public class AddTaskActivity extends Activity {
    private Uri selected;
    private EditText title, location;
    private Spinner status;
    private ImageView preview;
    private Button save;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.add_task);
        title = findViewById(R.id.title);
        location = findViewById(R.id.location);
        status = findViewById(R.id.status);
        preview = findViewById(R.id.photo);
        save = findViewById(R.id.save);
        status.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"قيد الانتظار","قيد التنفيذ","مكتملة"}));
        findViewById(R.id.pick).setOnClickListener(v -> startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1));
        save.setOnClickListener(v -> saveTask());
        if (state != null) showPhoto(state.getParcelable("photo"));
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putParcelable("photo", selected);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        if (request == 1 && result == RESULT_OK && data != null) showPhoto(data.getData());
    }
    private void showPhoto(Uri uri) {
        if (uri == null) return;
        try {
            preview.setImageBitmap(Photos.thumbnail(this, uri));
            selected = uri;
        } catch (Exception e) { Toast.makeText(this,"تعذّر فتح الصورة",Toast.LENGTH_SHORT).show(); }
    }
    private void saveTask() {
        TaskEntity task = new TaskEntity();
        task.title = title.getText().toString().trim();
        task.location = location.getText().toString().trim();
        task.status = status.getSelectedItem().toString();
        if (task.title.isEmpty()) { title.setError("أدخل عنوان المهمة"); return; }
        if (task.location.isEmpty()) { location.setError("أدخل الموقع"); return; }
        if (selected == null) { Toast.makeText(this,"اختر صورة للمهمة",Toast.LENGTH_SHORT).show(); return; }
        save.setEnabled(false);
        Uri source = selected;
        AppDatabase.worker.execute(() -> {
            File file = null;
            try {
                Bitmap bitmap = Photos.thumbnail(this, source);
                file = File.createTempFile("task-", ".png", getFilesDir());
                try (FileOutputStream out = new FileOutputStream(file)) {
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) throw new IOException();
                }
                task.photo = file.getName();
                AppDatabase.get(this).taskDao().insert(task);
                runOnUiThread(this::finish);
            } catch (Exception e) {
                if (file != null) file.delete();
                runOnUiThread(() -> { save.setEnabled(true); Toast.makeText(this,"تعذّر الحفظ، حاول مجدداً",Toast.LENGTH_SHORT).show(); });
            }
        });
    }
}
