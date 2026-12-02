package edu.tasky;
import android.content.Context;
import android.net.Uri;
import android.graphics.*;
import java.io.*;
class Photos {
    static Bitmap thumbnail(Context context, Uri uri) throws IOException {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) { BitmapFactory.decodeStream(in, null, opts); }
        opts.inSampleSize = 1;
        while (Math.max(opts.outWidth, opts.outHeight) / opts.inSampleSize > 800) opts.inSampleSize *= 2;
        opts.inJustDecodeBounds = false;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(in, null, opts);
            if (bitmap == null) throw new IOException("Invalid image");
            return bitmap;
        }
    }
}
