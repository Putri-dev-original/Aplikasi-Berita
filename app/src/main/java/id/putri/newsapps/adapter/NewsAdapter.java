package id.putri.newsapps.adapter;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import id.putri.newsapps.R;
import id.putri.newsapps.model.DataNews;
import id.putri.newsapps.ui.NewsActivity;
import id.putri.newsapps.util.Constans;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.MyViewHolder> {

    private final Context context;
    private final ArrayList<DataNews> newsList;

    public NewsAdapter(Context context, ArrayList<DataNews> newsList) {
        this.context = context;
        this.newsList = newsList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_news, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        DataNews currentNews = newsList.get(position);

        holder.title.setText(currentNews.title);
        Picasso.get().load(currentNews.image).into(holder.image);

        holder.txtDate.setText(currentNews.date);
        holder.txtReadTime.setText(currentNews.readTime);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, NewsActivity.class);
            intent.putExtra(Constans.EXTRA_NEWS, currentNews);

            // --- BAGIAN INI DIUBAH ---
            // Buat ActivityOptions untuk shared element transition
            ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(
                    (Activity) context,
                    holder.image, // ImageView yang akan dianimasikan
                    ViewCompat.getTransitionName(holder.image)); // Ambil transitionName

            context.startActivity(intent, options.toBundle());
            // ---------------------

            // HAPUS PANGGILAN overridePendingTransition YANG LAMA
        });
    }

    @Override
    public int getItemCount() {
        return newsList.size();
    }

    public void updateData(ArrayList<DataNews> newList) {
        newsList.clear();
        newsList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final ImageView image;
        final TextView txtDate;
        final TextView txtReadTime;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            image = itemView.findViewById(R.id.imgPost);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtReadTime = itemView.findViewById(R.id.txtReadTime);
        }
    }
}