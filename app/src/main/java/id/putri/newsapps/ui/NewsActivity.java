package id.putri.newsapps.ui;

import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import id.putri.newsapps.R;
import id.putri.newsapps.model.DataNews;
import id.putri.newsapps.util.Constans;

public class NewsActivity extends AppCompatActivity {

    private WebView mWebView;
    private ImageView imgDetail;
    private TextView txtTitleDetail;

    private ImageView imgBack;
    private ImageView imgAuthorDetail;
    private TextView txtAuthorNameDetail;
    private TextView txtDateDetail;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- TAMBAHKAN BARIS INI ---
        // Tunda transisi masuk. Kita akan memulainya setelah gambar dimuat.
        supportPostponeEnterTransition();
        // -------------------------

        setContentView(R.layout.activity_news);

        imgDetail = findViewById(R.id.imgDetail);
        txtTitleDetail = findViewById(R.id.txtTitleDetail);
        mWebView = findViewById(R.id.webData);

        imgBack = findViewById(R.id.imgBack);
        imgAuthorDetail = findViewById(R.id.imgAuthorDetail);
        txtAuthorNameDetail = findViewById(R.id.txtAuthorNameDetail);
        txtDateDetail = findViewById(R.id.txtDateDetail);

        // Atur tombol kembali
        imgBack.setOnClickListener(v -> {
            // --- GANTI finish() DENGAN INI ---
            // Memulai transisi keluar (zoom kembali)
            supportFinishAfterTransition();
            // ---------------------------------
        });

        DataNews dataNews;
        if (Build.VERSION.SDK_INT >= 33) {
            dataNews = getIntent().getParcelableExtra(Constans.EXTRA_NEWS, DataNews.class);
        } else {
            dataNews = getIntent().getParcelableExtra(Constans.EXTRA_NEWS);
        }

        if (dataNews != null) {
            txtTitleDetail.setText(dataNews.title);

            // --- BAGIAN PICASSO DIUBAH ---
            // Kita tambahkan Callback untuk tahu kapan gambar selesai dimuat
            Picasso.get()
                    .load(dataNews.image)
                    .into(imgDetail, new Callback() {
                        @Override
                        public void onSuccess() {
                            // Gambar berhasil dimuat, mulai transisi
                            supportStartPostponedEnterTransition();
                        }

                        @Override
                        public void onError(Exception e) {
                            // Gambar gagal dimuat, tetap mulai transisi
                            supportStartPostponedEnterTransition();
                        }
                    });
            // -----------------------------

            txtAuthorNameDetail.setText(dataNews.authorName);
            txtDateDetail.setText(dataNews.date);
            Picasso.get().load(dataNews.authorImage).placeholder(R.mipmap.ic_launcher_round).into(imgAuthorDetail);

            mWebView.loadDataWithBaseURL(null, "<head><style>img{max-width: 100%; width:auto; height: auto;}</style></head>" + dataNews.description, "text/html", "UTF-8", null);
        } else {
            Toast.makeText(this, "News data not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    // --- HAPUS FUNGSI finish() override YANG LAMA JIKA ADA ---
    // Kita tidak lagi menggunakan overridePendingTransition

    @Override
    protected void onDestroy() {
        // Ini untuk optimasi RAM WebView, biarkan saja
        if (mWebView != null) {
            ((ViewGroup) mWebView.getParent()).removeView(mWebView);
            mWebView.loadData("", "text/html", "UTF-8");
            mWebView.clearHistory();
            mWebView.removeAllViews();
            mWebView.destroy();
            mWebView = null;
        }
        super.onDestroy();
    }
}