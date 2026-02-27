package com.project_java.insta2.Adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.project_java.insta2.databinding.ItemStoryBinding;
import com.project_java.insta2.model.Post;
import com.project_java.insta2.view.StoryFullScreenActivity;

import java.util.List;

public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.StoryViewHolder> {

    private Context context;
    private List<Post> storyList;

    public StoryAdapter(Context context, List<Post> storyList) {
        this.context = context;
        this.storyList = storyList;
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStoryBinding binding = ItemStoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        Post story = storyList.get(position);

        // Okul No
        holder.binding.textOkulNo.setText(story.getOkulNo());

        // Base64 → Bitmap
        byte[] decoded = Base64.decode(story.getImageBase64(), Base64.DEFAULT);
        Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
        holder.binding.imageStory.setImageBitmap(bmp);

        // Tıklayınca tam ekran aç
        holder.binding.imageStory.setOnClickListener(v -> {
            Intent intent = new Intent(context, StoryFullScreenActivity.class);
            intent.putExtra("imageBase64", story.getImageBase64());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return storyList.size();
    }

    static class StoryViewHolder extends RecyclerView.ViewHolder {
        ItemStoryBinding binding;

        public StoryViewHolder(@NonNull ItemStoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
