package com.example.gamestorekeren;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class AdditionalImagesAdapter extends RecyclerView.Adapter<AdditionalImagesAdapter.ViewHolder> {
    private Context context;
    private List<String> images;

    public AdditionalImagesAdapter(Context context, List<String> images) {
        this.context = context;
        this.images = images != null ? images : new ArrayList<>();
    }

    public void setImages(List<String> images) {
        this.images = images != null ? images : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_additional_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (images != null && position < images.size()) {
            String imagePath = images.get(position);

            if (imagePath != null && !imagePath.isEmpty()) {
                Glide.with(context)
                        .load(imagePath)
                        .placeholder(R.drawable.ic_image)
                        .into(holder.ivAdditionalImage);
            } else {
                holder.ivAdditionalImage.setImageResource(R.drawable.ic_image);
            }
        }
    }

    @Override
    public int getItemCount() {
        return images != null ? images.size() : 0;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAdditionalImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAdditionalImage = itemView.findViewById(R.id.ivAdditionalImage);
        }
    }
}