package id.putri.newsapps.ui;

import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView; // Tetap dibutuhkan untuk PagerAdapter
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2; // --- BARU ---

import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import id.putri.newsapps.R;
import id.putri.newsapps.adapter.NewsAdapter;
import id.putri.newsapps.model.DataNews;
import id.putri.newsapps.model.NewsResponse;
import id.putri.newsapps.util.Constans;

public class MainActivity extends AppCompatActivity {
    RecyclerView recData;
    NewsAdapter posterAdapter;
    ArrayList<DataNews> newsList;
    ArrayList<DataNews> allNewsList;

    // --- DIUBAH ---
    // Variabel lama untuk hero card tunggal dihapus
    // (imgCover, heroCard, txtHeroTitle, imgHeroAuthor, txtHeroAuthorName, txtHeroDate)

    // --- BARU ---
    // Variabel untuk ViewPager2 dan navigasi
    ViewPager2 heroCardViewPager;
    HeroCardPagerAdapter heroCardAdapter;
    ImageView btnLeftArrow, btnRightArrow;
    ArrayList<DataNews> heroNewsList;
    // --- AKHIR BARU ---

    TextView txtFilterAll, txtFilterInternation, txtFilterMedia, txtFilterMagazine, txtFilterBusiness;
    TextView txtFilterGames, txtFilterCosplay, txtFilterEvent;
    List<TextView> filterTextViews;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        allNewsList = new ArrayList<>();
        heroNewsList = new ArrayList<>(); // --- BARU ---

        // --- DIUBAH ---
        // Hapus findViewById untuk hero card lama
        // heroCard = findViewById(R.id.heroCard);
        // ... dll ...

        // --- BARU ---
        // findViewById untuk ViewPager2 dan tombol
        heroCardViewPager = findViewById(R.id.heroCardViewPager);
        btnLeftArrow = findViewById(R.id.btnLeftArrow);
        btnRightArrow = findViewById(R.id.btnRightArrow);
        // --- AKHIR BARU ---

        txtFilterAll = findViewById(R.id.filterAll);
        txtFilterInternation = findViewById(R.id.filterInternation);
        txtFilterMedia = findViewById(R.id.filterMedia);
        txtFilterMagazine = findViewById(R.id.filterMagazine);
        txtFilterBusiness = findViewById(R.id.filterBusiness);
        txtFilterGames = findViewById(R.id.filterGames);
        txtFilterCosplay = findViewById(R.id.filterCosplay);
        txtFilterEvent = findViewById(R.id.filterEvent);

        filterTextViews = Arrays.asList(txtFilterAll, txtFilterInternation, txtFilterMedia,
                txtFilterMagazine, txtFilterBusiness,
                txtFilterGames, txtFilterCosplay, txtFilterEvent);

        recData = findViewById(R.id.rec_data);
        recData.setHasFixedSize(true);
        recData.setLayoutManager(new LinearLayoutManager(MainActivity.this));

        newsList = new ArrayList<>();
        posterAdapter = new NewsAdapter(MainActivity.this, newsList);
        recData.setAdapter(posterAdapter);

        // --- BARU ---
        // Setup adapter untuk ViewPager2
        heroCardAdapter = new HeroCardPagerAdapter(this, heroNewsList);
        heroCardViewPager.setAdapter(heroCardAdapter);

        // Setup listener tombol navigasi ViewPager2
        btnLeftArrow.setOnClickListener(v -> {
            int currentItem = heroCardViewPager.getCurrentItem();
            if (currentItem > 0) {
                heroCardViewPager.setCurrentItem(currentItem - 1, true);
            }
        });

        btnRightArrow.setOnClickListener(v -> {
            int currentItem = heroCardViewPager.getCurrentItem();
            if (currentItem < heroCardAdapter.getItemCount() - 1) {
                heroCardViewPager.setCurrentItem(currentItem + 1, true);
            }
        });
        // --- AKHIR BARU ---


        getDataNews();
        setupFilterListeners();
    }

    public String loadJSONFromAsset() {
        String json = null;
        try {
            InputStream is = getAssets().open("image/news.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    public void getDataNews() {
        try {
            Gson gson = new Gson();
            NewsResponse newsResponse = gson.fromJson(loadJSONFromAsset(), NewsResponse.class);

            if (newsResponse != null && newsResponse.dataNews != null && !newsResponse.dataNews.isEmpty()) {
                allNewsList.clear();
                allNewsList.addAll(newsResponse.dataNews);

                heroNewsList.clear(); // --- BARU ---

                // --- DIUBAH ---
                // Ambil beberapa berita (misal: 3) untuk ViewPager
                int heroCount = Math.min(allNewsList.size(), 3); // Ambil maks 3 berita
                for (int i = 0; i < heroCount; i++) {
                    // Ambil item dari awal list dan tambahkan ke heroNewsList
                    // remove(0) akan mengambil dan menghapus item, sehingga allNewsList sisanya
                    heroNewsList.add(allNewsList.remove(0));
                }

                // Beri tahu adapter ViewPager bahwa data telah berubah
                heroCardAdapter.notifyDataSetChanged(); // --- BARU ---

                // Hapus logika lama untuk mengisi hero card tunggal
                // DataNews coverNews = allNewsList.remove(0);
                // Picasso.get().load(coverNews.image).into(imgCover);
                // ... dll ...
                // heroCard.setOnClickListener(v -> { ... });

                // Sisa allNewsList akan ditampilkan di RecyclerView di bawah
                filterNewsList("All");
                setActiveFilter(txtFilterAll);

            } else {
                Toast.makeText(MainActivity.this, "Gagal memuat data berita.", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(MainActivity.this, "Error parsing JSON", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void setupFilterListeners() {
        txtFilterAll.setOnClickListener(v -> {
            filterNewsList("All");
            setActiveFilter(txtFilterAll);
        });

        txtFilterInternation.setOnClickListener(v -> {
            filterNewsList("Internation");
            setActiveFilter(txtFilterInternation);
        });

        txtFilterMedia.setOnClickListener(v -> {
            filterNewsList("Media");
            setActiveFilter(txtFilterMedia);
        });

        txtFilterMagazine.setOnClickListener(v -> {
            filterNewsList("Magazine");
            setActiveFilter(txtFilterMagazine);
        });

        txtFilterBusiness.setOnClickListener(v -> {
            filterNewsList("Business");
            setActiveFilter(txtFilterBusiness);
        });

        txtFilterGames.setOnClickListener(v -> {
            filterNewsList("Games");
            setActiveFilter(txtFilterGames);
        });

        txtFilterCosplay.setOnClickListener(v -> {
            filterNewsList("Cosplay");
            setActiveFilter(txtFilterCosplay);
        });

        txtFilterEvent.setOnClickListener(v -> {
            filterNewsList("Event");
            setActiveFilter(txtFilterEvent);
        });
    }

    private void filterNewsList(String category) {
        ArrayList<DataNews> filteredList = new ArrayList<>();

        if (category.equals("All")) {
            filteredList.addAll(allNewsList);
        } else {
            for (DataNews news : allNewsList) {
                if (news.category != null && news.category.equalsIgnoreCase(category)) {
                    filteredList.add(news);
                }
            }
        }
        posterAdapter.updateData(filteredList);
    }

    private void setActiveFilter(TextView activeTextView) {
        // --- DIUBAH ---
        // Menggunakan warna pinky theme sesuai XML
        int inactiveColor = Color.parseColor("#AAAAAA");
        int activeColor = Color.parseColor("#E91E63");

        for (TextView tv : filterTextViews) {
            tv.setTextColor(inactiveColor); // Warna non-aktif
            tv.setTypeface(null, Typeface.NORMAL);
        }
        activeTextView.setTextColor(activeColor); // Warna aktif
        activeTextView.setTypeface(null, Typeface.BOLD);
    }


    // =================================================================
    // --- INNER CLASS BARU UNTUK VIEWPAGER2 ADAPTER ---
    // =================================================================

    public class HeroCardPagerAdapter extends RecyclerView.Adapter<HeroCardPagerAdapter.HeroViewHolder> {

        private Context context;
        private ArrayList<DataNews> heroNewsList;

        public HeroCardPagerAdapter(Context context, ArrayList<DataNews> heroNewsList) {
            this.context = context;
            this.heroNewsList = heroNewsList;
        }

        @NonNull
        @Override
        public HeroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // Gunakan layout item_hero_slide.xml yang Anda buat
            View view = LayoutInflater.from(context).inflate(R.layout.item_hero_slide, parent, false);
            return new HeroViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull HeroViewHolder holder, int position) {
            DataNews coverNews = heroNewsList.get(position);

            // Logika yang sebelumnya ada di getDataNews() dipindahkan ke sini
            Picasso.get().load(coverNews.image).into(holder.imgCover);
            holder.txtHeroTitle.setText(coverNews.title);
            holder.txtHeroAuthorName.setText(coverNews.authorName);
            holder.txtHeroDate.setText(coverNews.date);
            Picasso.get().load(coverNews.authorImage).placeholder(R.mipmap.ic_launcher_round).into(holder.imgHeroAuthor);

            // Set OnClickListener untuk setiap item slide
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, NewsActivity.class);
                intent.putExtra(Constans.EXTRA_NEWS, coverNews);

                ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(
                        (MainActivity) context,
                        holder.imgCover, // ImageView yang akan dianimasikan
                        ViewCompat.getTransitionName(holder.imgCover)); // Ambil transitionName

                context.startActivity(intent, options.toBundle());
            });
        }

        @Override
        public int getItemCount() {
            return heroNewsList.size();
        }

        // ViewHolder untuk item slide
        public class HeroViewHolder extends RecyclerView.ViewHolder {
            ImageView imgCover;
            TextView txtHeroTitle;
            ImageView imgHeroAuthor;
            TextView txtHeroAuthorName;
            TextView txtHeroDate;

            public HeroViewHolder(@NonNull View itemView) {
                super(itemView);
                // findViewById untuk komponen di dalam item_hero_slide.xml
                imgCover = itemView.findViewById(R.id.img_cover);
                txtHeroTitle = itemView.findViewById(R.id.txtHeroTitle);
                imgHeroAuthor = itemView.findViewById(R.id.imgHeroAuthor);
                txtHeroAuthorName = itemView.findViewById(R.id.txtHeroAuthorName);
                txtHeroDate = itemView.findViewById(R.id.txtHeroDate);
            }
        }
    }
}