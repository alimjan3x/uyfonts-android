package com.alimjan3x.uyfonts;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Scans bundled font assets and exposes metadata helpers. */
public final class FontRepository {

    public static final String CATEGORY_UKIJ = "ukij";
    public static final String CATEGORY_ALKATIP = "alkatip";
    public static final String CATEGORY_OTHER = "other";
    public static final String CATEGORY_ALL = "all";

    private static final String FONT_DIR = "fonts";

    private FontRepository() {
    }

    public static List<FontItem> load(Context context) {
        List<FontItem> result = new ArrayList<>();
        AssetManager assets = context.getAssets();
        try {
            String[] files = assets.list(FONT_DIR);
            if (files == null) {
                return result;
            }
            for (String file : files) {
                String lower = file.toLowerCase(Locale.ROOT);
                if (!lower.endsWith(".ttf") && !lower.endsWith(".otf")) {
                    continue;
                }
                int dot = file.lastIndexOf('.');
                String name = file.substring(0, dot);
                String ext = file.substring(dot + 1).toUpperCase(Locale.ROOT);
                String category;
                if (lower.startsWith("ukij")) {
                    category = CATEGORY_UKIJ;
                } else if (lower.startsWith("alkatip")) {
                    category = CATEGORY_ALKATIP;
                } else {
                    category = CATEGORY_OTHER;
                }
                String path = FONT_DIR + "/" + file;
                result.add(new FontItem(path, file, name, ext, category, assetSize(assets, path)));
            }
        } catch (IOException ignored) {
            // assets/fonts is missing or unreadable; return whatever was collected.
        }
        Collections.sort(result, (a, b) -> a.name.compareToIgnoreCase(b.name));
        return result;
    }

    private static long assetSize(AssetManager assets, String path) {
        try (AssetFileDescriptor fd = assets.openFd(path)) {
            return fd.getLength();
        } catch (Exception ignored) {
            // Fallback for compressed assets.
        }
        long total = 0;
        try (InputStream in = assets.open(path)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                total += read;
            }
        } catch (IOException ignored) {
            return 0;
        }
        return total;
    }

    public static String formatSize(long bytes) {
        if (bytes <= 0) {
            return "-";
        }
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024.0) {
            return String.format(Locale.US, "%.0f KB", kb);
        }
        return String.format(Locale.US, "%.1f MB", kb / 1024.0);
    }

    public static String categoryLabel(Context context, String category) {
        if (CATEGORY_UKIJ.equals(category)) {
            return context.getString(R.string.source_ukij);
        }
        if (CATEGORY_ALKATIP.equals(category)) {
            return context.getString(R.string.source_alkatip);
        }
        return context.getString(R.string.source_other);
    }
}
