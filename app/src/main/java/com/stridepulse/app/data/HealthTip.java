package com.stridepulse.app.data;

public class HealthTip {
    public final String category;
    public final String title;
    public final String summary;
    public final String detail;
    public final int colorRes;
    public final int tintColorRes;
    public final int iconRes;

    public HealthTip(String category, String title, String summary, String detail,
                     int colorRes, int tintColorRes, int iconRes) {
        this.category = category;
        this.title = title;
        this.summary = summary;
        this.detail = detail;
        this.colorRes = colorRes;
        this.tintColorRes = tintColorRes;
        this.iconRes = iconRes;
    }
}
