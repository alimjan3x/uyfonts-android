package com.alimjan3x.uyfonts;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.alimjan3x.uyfonts.databinding.ActivityMainBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

/** Font list with live previews, search and source filters. */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FontAdapter adapter;
    private final List<FontItem> allFonts = new ArrayList<>();
    private String category = FontRepository.CATEGORY_ALL;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Ui.setupEdgeToEdge(this, binding.getRoot());

        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_about) {
                showAbout();
                return true;
            }
            return false;
        });

        adapter = new FontAdapter(this, item -> {
            Intent intent = new Intent(this, FontDetailActivity.class);
            intent.putExtra(FontDetailActivity.EXTRA_ASSET, item.assetPath);
            intent.putExtra(FontDetailActivity.EXTRA_NAME, item.name);
            intent.putExtra(FontDetailActivity.EXTRA_CATEGORY, item.category);
            intent.putExtra(FontDetailActivity.EXTRA_SIZE, item.size);
            startActivity(intent);
        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        binding.chipAll.setOnClickListener(v -> selectCategory(FontRepository.CATEGORY_ALL));
        binding.chipUkij.setOnClickListener(v -> selectCategory(FontRepository.CATEGORY_UKIJ));
        binding.chipAlkatip.setOnClickListener(v -> selectCategory(FontRepository.CATEGORY_ALKATIP));
        binding.chipOther.setOnClickListener(v -> selectCategory(FontRepository.CATEGORY_OTHER));

        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilter();
            }
        });

        Executors.newSingleThreadExecutor().execute(() -> {
            List<FontItem> loaded = FontRepository.load(getApplicationContext());
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                allFonts.clear();
                allFonts.addAll(loaded);
                applyFilter();
            });
        });
    }

    private void selectCategory(String value) {
        category = value;
        applyFilter();
    }

    private void applyFilter() {
        List<FontItem> filtered = new ArrayList<>();
        for (FontItem item : allFonts) {
            if (!FontRepository.CATEGORY_ALL.equals(category) && !category.equals(item.category)) {
                continue;
            }
            if (!query.isEmpty() && !item.name.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            filtered.add(item);
        }
        adapter.submit(filtered);
        binding.countText.setText(getString(R.string.count_fonts, filtered.size()));
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }
}
