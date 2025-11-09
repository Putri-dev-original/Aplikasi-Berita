package id.putri.newsapps.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class DataNews implements Parcelable {

    @SerializedName("title_news")
    public String title;
    @SerializedName("image_link")
    public String image;
    @SerializedName("link_news")
    public String description;
    @SerializedName("author_name")
    public String authorName;
    @SerializedName("author_image")
    public String authorImage;
    @SerializedName("date_published")
    public String date;
    @SerializedName("read_time")
    public String readTime;

    // --- BIDANG BARU DITAMBAHKAN ---
    @SerializedName("category_news")
    public String category;
    // --------------------------------

    public DataNews() {
    }

    protected DataNews(Parcel in) {
        title = in.readString();
        image = in.readString();
        description = in.readString();
        authorName = in.readString();
        authorImage = in.readString();
        date = in.readString();
        readTime = in.readString();
        // --- BACA DARI PARCEL ---
        category = in.readString();
        // ------------------------
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(title);
        dest.writeString(image);
        dest.writeString(description);
        dest.writeString(authorName);
        dest.writeString(authorImage);
        dest.writeString(date);
        dest.writeString(readTime);
        // --- TULIS KE PARCEL ---
        dest.writeString(category);
        // -----------------------
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<DataNews> CREATOR = new Creator<DataNews>() {
        @Override
        public DataNews createFromParcel(Parcel in) {
            return new DataNews(in);
        }

        @Override
        public DataNews[] newArray(int size) {
            return new DataNews[size];
        }
    };
}