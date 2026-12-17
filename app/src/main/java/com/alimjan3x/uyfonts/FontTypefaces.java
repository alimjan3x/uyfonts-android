package com.alimjan3x.uyfonts;

import android.content.Context;
import android.graphics.Typeface;
import android.util.LruCache;

/** Creates and caches Typeface instances loaded from assets. */
public final class FontTypefaces {

    private static final LruCache<String, Typeface> CACHE = new LruCache<>(24);

    private FontTypefaces() {
    }

    /** Returns the typeface for the given asset path, or null when it cannot be parsed. */
    public static Typeface get(Context context, String assetPath) {
        Typeface cached = CACHE.get(assetPath);
        if (cached != null) {
            return cached;
        }
        try {
            Typeface typeface = Typeface.createFromAsset(context.getAssets(), assetPath);
            if (typeface != null) {
                CACHE.put(assetPath, typeface);
            }
            return typeface;
        } catch (Exception e) {
            return null;
        }
    }
}
