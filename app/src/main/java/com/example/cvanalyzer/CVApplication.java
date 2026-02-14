package com.example.cvanalyzer;

import android.app.Application;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;

public class CVApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        PDFBoxResourceLoader.init(getApplicationContext());
    }
}
