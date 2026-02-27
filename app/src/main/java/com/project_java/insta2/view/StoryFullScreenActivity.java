package com.project_java.insta2.view;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.project_java.insta2.R;

public class StoryFullScreenActivity extends AppCompatActivity {

    private ImageView fullScreenStoryImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story_fullscreen);

        fullScreenStoryImage = findViewById(R.id.fullScreenStoryImage);

        // Intent ile gelen Base64 resmi al
        String imageBase64 = getIntent().getStringExtra("imageBase64");
        if (imageBase64 != null) {
            byte[] decoded = Base64.decode(imageBase64, Base64.DEFAULT);
            Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
            fullScreenStoryImage.setImageBitmap(bmp);
        }
    }
}
