package com.project_java.insta2.view;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.project_java.insta2.R;

public class MainActivity extends AppCompatActivity {

    private EditText editTextOkulNo, editTextSifre;
    private Button buttonGiris, buttonKaydol;
    private RadioGroup radioGroupFiltre;
    private RadioButton radioTumMezunlar, radioSadeceBolumum;
    private FirebaseFirestore db;

    // Sabit değişkenler
    public static final String EXTRA_SADECE_BOLUMUM_FILTRE = "sadeceBolumumFiltre";
    public static final String EXTRA_USER_BOLUM = "userBolum";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bileşenlerin Tanımlanması
        editTextOkulNo = findViewById(R.id.editTextOkulNo);
        editTextSifre = findViewById(R.id.editTextSifre);
        buttonGiris = findViewById(R.id.buttonGiris);
        buttonKaydol = findViewById(R.id.buttonKaydol);

        radioGroupFiltre = findViewById(R.id.radioGroupFiltre);
        radioSadeceBolumum = findViewById(R.id.radioSadeceBolumum);
        radioTumMezunlar = findViewById(R.id.radioTumMezunlar);

        db = FirebaseFirestore.getInstance();

        // 🔹 KAYDOL BUTONU → KAYIT EKRANINA GEÇİŞ
        buttonKaydol.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // 🔹 GİRİŞ BUTONU → KONTROL VE ANA SAYFAYA GEÇİŞ
        buttonGiris.setOnClickListener(v -> {
            String okulNo = editTextOkulNo.getText().toString().trim();
            String sifre = editTextSifre.getText().toString().trim();

            if (okulNo.isEmpty() || sifre.isEmpty()) {
                Toast.makeText(this, "Lütfen Okul No ve Şifre girin", Toast.LENGTH_SHORT).show();
                return;
            }

            db.collection("users").document(okulNo)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String storedSifre = documentSnapshot.getString("sifre");
                            // Firestore'dan kullanıcının bölümünü al
                            String userBolum = documentSnapshot.getString("bolum");

                            if (sifre.equals(storedSifre)) {
                                Toast.makeText(this, "Giriş başarılı!", Toast.LENGTH_SHORT).show();

                                // ✅ Okul No bilgisini kaydet (Oturum yönetimi için)
                                SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                                prefs.edit().putString("okulNo", okulNo).apply();

                                // ✅ Filtre Durumunu Belirle
                                boolean isSadeceBolumumSecili = radioSadeceBolumum.isChecked();

                                // ✅ Ana sayfaya geç
                                Intent intent = new Intent(MainActivity.this, AnaSayfaActivity.class);

                                // 💡 FİLTRE DURUMUNU VE BÖLÜMÜ AKTAR
                                intent.putExtra(EXTRA_SADECE_BOLUMUM_FILTRE, isSadeceBolumumSecili);
                                intent.putExtra(EXTRA_USER_BOLUM, userBolum);

                                startActivity(intent);
                                finish();

                            } else {
                                Toast.makeText(this, "Hatalı şifre!", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Kullanıcı bulunamadı!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Hata: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });
    }
}