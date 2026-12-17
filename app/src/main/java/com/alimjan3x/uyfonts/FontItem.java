package com.alimjan3x.uyfonts;

/** Immutable metadata for a font bundled in assets/fonts. */
public final class FontItem {

    public final String assetPath;
    public final String fileName;
    public final String name;
    public final String ext;
    public final String category;
    public final long size;

    public FontItem(String assetPath, String fileName, String name, String ext, String category, long size) {
        this.assetPath = assetPath;
        this.fileName = fileName;
        this.name = name;
        this.ext = ext;
        this.category = category;
        this.size = size;
    }
}
