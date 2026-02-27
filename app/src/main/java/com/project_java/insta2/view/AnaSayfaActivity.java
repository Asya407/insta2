package com.project_java.insta2.view;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.project_java.insta2.Adapter.PostAdapter;
import com.project_java.insta2.Adapter.StoryAdapter;
import com.project_java.insta2.R;
import com.project_java.insta2.model.Post;

import java.util.ArrayList;
import java.util.List;

public class AnaSayfaActivity extends AppCompatActivity {

    private static final String TAG = "AnaSayfaDebug";

    private RecyclerView recyclerViewPosts, recyclerViewStories;
    private PostAdapter postAdapter;
    private StoryAdapter storyAdapter;
    private List<Post> postList = new ArrayList<>();
    private List<Post> storyList = new ArrayList<>();
    private FirebaseFirestore db;

    private ImageButton buttonAdd, buttonCikis, buttonProfile;

    // Filtreleme
    private boolean isSadeceBolumumFiltreAcik = false;
    private String kullaniciBolumu = null;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_anasayfa);

        db = FirebaseFirestore.getInstance();

        recyclerViewPosts = findViewById(R.id.recyclerViewPosts);
        recyclerViewStories = findViewById(R.id.recyclerViewStories);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonCikis = findViewById(R.id.buttonCikis);
        buttonProfile = findViewById(R.id.buttonProfile);

        recyclerViewPosts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewStories.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        postAdapter = new PostAdapter(postList);
        storyAdapter = new StoryAdapter(this, storyList);

        recyclerViewPosts.setAdapter(postAdapter);
        recyclerViewStories.setAdapter(storyAdapter);

        setupFiltreleme();

        loadFilteredUsersAndPosts();
        loadFilteredUsersAndStories();

        buttonAdd.setOnClickListener(v ->
                startActivity(new Intent(this, UploadActivity.class)));

        buttonCikis.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            prefs.edit().clear().apply();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        buttonProfile.setOnClickListener(v ->
                Toast.makeText(this, "Profil yakında eklenecek!", Toast.LENGTH_SHORT).show());
    }

    /**
     * Filtre parametrelerini al
     */
    private void setupFiltreleme() {
        Intent intent = getIntent();

        isSadeceBolumumFiltreAcik =
                intent.getBooleanExtra(MainActivity.EXTRA_SADECE_BOLUMUM_FILTRE, false);

        kullaniciBolumu = intent.getStringExtra(MainActivity.EXTRA_USER_BOLUM);

        Log.d(TAG, "Kullanıcı Bölümü: " + kullaniciBolumu);

        if (isSadeceBolumumFiltreAcik && kullaniciBolumu != null) {
            Toast.makeText(this,
                    "Filtre açık: Sadece " + kullaniciBolumu + " paylaşımları gösteriliyor",
                    Toast.LENGTH_LONG).show();
        } else {
            kullaniciBolumu = null;
        }
    }

    // -----------------------------------------------------------------------------------------
    // 1) USERS TABLOSUNDAN BÖLÜME AİT KULLANICILARI BUL
    // -----------------------------------------------------------------------------------------
    private void loadFilteredUsersAndPosts() {

        if (!isSadeceBolumumFiltreAcik || kullaniciBolumu == null) {
            // Filtre kapalı → tüm postları getir
            loadPosts(null);
            return;
        }

        db.collection("users")
                .whereEqualTo("bolum", kullaniciBolumu)
                .get()
                .addOnSuccessListener(userQuery -> {

                    List<String> userIdList = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : userQuery) {
                        userIdList.add(doc.getId());
                    }

                    loadPosts(userIdList);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Bölüm kullanıcıları alınamadı!", Toast.LENGTH_SHORT).show());
    }

    // -----------------------------------------------------------------------------------------
    // 2) USERS ID'LERİNE GÖRE POSTLARI GETİR
    // -----------------------------------------------------------------------------------------
    private void loadPosts(List<String> userIdList) {

        Query query = db.collection("posts");

        if (userIdList != null && !userIdList.isEmpty()) {
            query = query.whereIn("userId", userIdList);
        }

        query = query.orderBy("timestamp", Query.Direction.DESCENDING);

        query.get()
                .addOnSuccessListener(postQuery -> {
                    postList.clear();

                    for (QueryDocumentSnapshot doc : postQuery) {
                        Post post = doc.toObject(Post.class);

                        if ("Gönderi".equals(post.getTip())) {
                            postList.add(post);
                        }
                    }

                    postAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Gönderiler alınamadı!", Toast.LENGTH_SHORT).show());
    }

    // -----------------------------------------------------------------------------------------
    // STORY İÇİN AYNI SİSTEM
    // -----------------------------------------------------------------------------------------
    private void loadFilteredUsersAndStories() {

        if (!isSadeceBolumumFiltreAcik || kullaniciBolumu == null) {
            loadStories(null);
            return;
        }

        db.collection("users")
                .whereEqualTo("bolum", kullaniciBolumu)
                .get()
                .addOnSuccessListener(userQuery -> {

                    List<String> userIdList = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : userQuery) {
                        userIdList.add(doc.getId());
                    }

                    loadStories(userIdList);
                });
    }

    private void loadStories(List<String> userIdList) {

        Query query = db.collection("posts");

        if (userIdList != null && !userIdList.isEmpty()) {
            query = query.whereIn("userId", userIdList);
        }

        query = query.orderBy("timestamp", Query.Direction.DESCENDING);

        query.get()
                .addOnSuccessListener(storyQuery -> {
                    storyList.clear();

                    for (QueryDocumentSnapshot doc : storyQuery) {
                        Post post = doc.toObject(Post.class);

                        if ("Hikaye".equals(post.getTip())) {
                            storyList.add(post);
                        }
                    }

                    storyAdapter.notifyDataSetChanged();
                });
    }
}
