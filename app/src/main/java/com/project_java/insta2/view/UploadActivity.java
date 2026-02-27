package com.project_java.insta2.view;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.project_java.insta2.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class UploadActivity extends AppCompatActivity {

    private ImageView imageViewPreview;
    private EditText editTextYorum;
    private RadioGroup radioGroupTip;
    private Button buttonSecResim, buttonYukle;

    private Uri imageUri;
    private FirebaseFirestore db;

    private final ActivityResultLauncher<Intent> selectImageLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            imageUri = result.getData().getData();
                            imageViewPreview.setImageURI(imageUri);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);

        imageViewPreview = findViewById(R.id.imageViewPreview);
        editTextYorum = findViewById(R.id.editTextYorum);
        radioGroupTip = findViewById(R.id.radioGroupTip);
        buttonSecResim = findViewById(R.id.buttonSecResim);
        buttonYukle = findViewById(R.id.buttonYukle);

        db = FirebaseFirestore.getInstance();

        // 🔹 Girişte kaydedilen okul numarasını al
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String okulNo = prefs.getString("okulNo", null);

        if (okulNo == null) {
            Toast.makeText(this, "Okul numarası bulunamadı. Lütfen tekrar giriş yapın!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        buttonSecResim.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            selectImageLauncher.launch(intent);
        });

        buttonYukle.setOnClickListener(v -> {
            if (imageUri == null) {
                Toast.makeText(this, "Lütfen bir resim seçin!", Toast.LENGTH_SHORT).show();
                return;
            }

            int secilenTipId = radioGroupTip.getCheckedRadioButtonId();
            if (secilenTipId == -1) {
                Toast.makeText(this, "Gönderi veya Hikaye seçin!", Toast.LENGTH_SHORT).show();
                return;
            }

            String tip = (secilenTipId == R.id.radioGonderi) ? "Gönderi" : "Hikaye";
            String yorum = editTextYorum.getText().toString().trim();

            kaydetGonderi(okulNo, tip, yorum);
        });
    }

    private void kaydetGonderi(String okulNo, String tip, String yorum) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos);
            String imageBase64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

            Map<String, Object> postMap = new HashMap<>();
            postMap.put("okulNo", okulNo);
            postMap.put("tip", tip);
            postMap.put("yorum", yorum);
            postMap.put("imageBase64", imageBase64);
            postMap.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

            db.collection("posts").add(postMap)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Gönderi kaydedildi!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Hata: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Resim okunamadı!", Toast.LENGTH_SHORT).show();
        }
    }
}
