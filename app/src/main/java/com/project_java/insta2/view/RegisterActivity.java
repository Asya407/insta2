package com.project_java.insta2.view;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;

import com.google.firebase.firestore.FirebaseFirestore;
import com.project_java.insta2.R;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextAd, editTextSoyad, editTextBolum, editTextOkulNo, editTextSifre;
    private Button buttonKaydol;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = FirebaseFirestore.getInstance();

        editTextAd = findViewById(R.id.editTextAd);
        editTextSoyad = findViewById(R.id.editTextSoyad);
        editTextBolum = findViewById(R.id.editTextBolum);
        editTextOkulNo = findViewById(R.id.editTextOkulNo);
        editTextSifre = findViewById(R.id.editTextSifre);
        buttonKaydol = findViewById(R.id.buttonKaydol);

        buttonKaydol.setOnClickListener(v -> {
            String ad = editTextAd.getText().toString().trim();
            String soyad = editTextSoyad.getText().toString().trim();
            String bolum = editTextBolum.getText().toString().trim();
            String okulNo = editTextOkulNo.getText().toString().trim();
            String sifre = editTextSifre.getText().toString().trim();

            if (ad.isEmpty() || soyad.isEmpty() || bolum.isEmpty() || okulNo.isEmpty() || sifre.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> user = new HashMap<>();
            user.put("ad", ad);
            user.put("soyad", soyad);
            user.put("bolum", bolum);
            user.put("okulNo", okulNo);
            user.put("sifre", sifre);

            db.collection("users").document(okulNo)
                    .set(user)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Kayıt başarılı!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Kayıt başarısız: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }
}
