package id.putri.newsapps.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class NewsResponse {
    @SerializedName("DATA_NEWS")
    public ArrayList<DataNews> dataNews;
}