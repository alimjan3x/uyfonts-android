package com.alimjan3x.uyfonts;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.alimjan3x.uyfonts.databinding.ActivityDetailBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/** Font preview screen with custom sample text, size, alphabet and export/share. */
public class FontDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ASSET = "asset";
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_CATEGORY = "category";
    public static final String EXTRA_SIZE = "size";

    private ActivityDetailBinding binding;
    private String assetPath;
    private String fileName;
    private String ext;
    private String mime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        assetPath = getIntent().getStringExtra(EXTRA_ASSET);
        if (assetPath == null) {
            finish();
            return;
        }
        String displayName = getIntent().getStringExtra(EXTRA_NAME);
        String category = getIntent().getStringExtra(EXTRA_CATEGORY);
        long size = getIntent().getLongExtra(EXTRA_SIZE, 0L);

        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Ui.setupEdgeToEdge(this, binding.getRoot());

        fileName = assetPath.substring(assetPath.lastIndexOf('/') + 1);
        int dot = fileName.lastIndexOf('.');
        ext = dot >= 0 ? fileName.substring(dot + 1).toUpperCase(Locale.ROOT) : "";
        mime = "OTF".equals(ext) ? "font/otf" : "font/ttf";

        binding.toolbar.setTitle(displayName != null ? displayName : fileName);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        Typeface typeface = FontTypefaces.get(this, assetPath);
        if (typeface == null) {
            Toast.makeText(this, R.string.load_failed, Toast.LENGTH_SHORT).show();
        } else {
            binding.previewText.setTypeface(typeface);
            binding.alphabetText.setTypeface(typeface);
        }

        binding.sampleInput.setText(R.string.preview_sample);
        binding.sampleInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                binding.previewText.setText(text.trim().isEmpty()
                        ? getString(R.string.preview_sample) : text);
            }
        });

        binding.sizeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                applySize(16 + progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        applySize(16 + binding.sizeSeek.getProgress());

        binding.darkSwitch.setOnCheckedChangeListener(
                (buttonView, isChecked) -> applyPreviewColors(isChecked));
        applyPreviewColors(binding.darkSwitch.isChecked());

        String source = category != null
                ? FontRepository.categoryLabel(this, category)
                : getString(R.string.source_other);
        binding.infoText.setText(
                getString(R.string.info_file) + ": " + fileName + "\n"
                        + getString(R.string.info_format) + ": " + ext + "\n"
                        + getString(R.string.info_size) + ": " + FontRepository.formatSize(size) + "\n"
                        + getString(R.string.info_source) + ": " + source);

        binding.exportBtn.setOnClickListener(v -> exportFont());
        binding.shareBtn.setOnClickListener(v -> shareFont());
    }

    private void applySize(int sp) {
        binding.previewText.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        binding.sizeValue.setText(sp + "sp");
    }

    private void applyPreviewColors(boolean dark) {
        int background = ContextCompat.getColor(this,
                dark ? R.color.previewBgDark : R.color.previewBg);
        int foreground = ContextCompat.getColor(this,
                dark ? R.color.previewTextDark : R.color.previewText);
        binding.previewCard.setCardBackgroundColor(background);
        binding.previewText.setTextColor(foreground);
    }

    private void exportFont() {
        try {
            String displayPath;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, mime);
                values.put(MediaStore.Downloads.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/UyghurFonts");
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri uri = getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    throw new IOException("MediaStore insert failed");
                }
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out == null) {
                        throw new IOException("No output stream");
                    }
                    copyAsset(assetPath, out);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(uri, done, null, null);
                displayPath = "Download/UyghurFonts/" + fileName;
            } else {
                File dir = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                        "UyghurFonts");
                if (!dir.exists() && !dir.mkdirs()) {
                    throw new IOException("Cannot create directory");
                }
                File outFile = new File(dir, fileName);
                try (OutputStream out = new FileOutputStream(outFile)) {
                    copyAsset(assetPath, out);
                }
                displayPath = outFile.getAbsolutePath();
            }
            Toast.makeText(this, getString(R.string.export_done, displayPath), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.export_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareFont() {
        try {
            File dir = new File(getCacheDir(), "fonts");
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("Cannot create cache directory");
            }
            File file = new File(dir, fileName);
            try (OutputStream out = new FileOutputStream(file)) {
                copyAsset(assetPath, out);
            }
            Uri uri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", file);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType(mime);
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, getString(R.string.share_font)));
        } catch (Exception e) {
            Toast.makeText(this, R.string.share_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void copyAsset(String path, OutputStream out) throws IOException {
        try (InputStream in = getAssets().open(path)) {
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
        }
    }
}
