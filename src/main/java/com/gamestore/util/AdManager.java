package com.gamestore.util;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AdManager {

    private final ImageView bannerView;
    private ScheduledExecutorService executorService;
    private final List<String> adUrls;
    private int currentIndex = 0;

    public AdManager(ImageView bannerView) {
        this.bannerView = bannerView;
        this.adUrls = List.of(
            "https://via.placeholder.com/800x150/1e1e2e/ffffff?text=SUMMER+SALE+50%25+OFF",
            "https://via.placeholder.com/800x150/331e2e/ffffff?text=NEW+RELEASES+THIS+WEEK",
            "https://via.placeholder.com/800x150/1e332e/ffffff?text=PRE-ORDER+SILK+SONG+NOW"
        );
    }

    public void start() {
        if (executorService != null && !executorService.isShutdown()) return;
        
        executorService = Executors.newSingleThreadScheduledExecutor();
        executorService.scheduleAtFixedRate(() -> {
            if (adUrls.isEmpty()) return;
            
            String url = adUrls.get(currentIndex);
            Image image = new Image(url, 800, 150, false, true, true); // true for background loading
            
            Platform.runLater(() -> {
                bannerView.setImage(image);
            });
            
            currentIndex = (currentIndex + 1) % adUrls.size();
        }, 0, 5, TimeUnit.SECONDS); // rotate every 5 seconds
    }

    public void stop() {
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }
}
