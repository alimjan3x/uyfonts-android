package com.alimjan3x.uyfonts;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alimjan3x.uyfonts.databinding.ItemFontBinding;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter that previews every font using its own glyphs. */
public class FontAdapter extends RecyclerView.Adapter<FontAdapter.ViewHolder> {

    public interface Listener {
        void onFontClick(FontItem item);
    }

    private final List<FontItem> items = new ArrayList<>();
    private final LayoutInflater inflater;
    private final Context context;
    private final Listener listener;

    public FontAdapter(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
        this.inflater = LayoutInflater.from(context);
    }

    public void submit(List<FontItem> data) {
        items.clear();
        items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFontBinding binding = ItemFontBinding.inflate(inflater, parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FontItem item = items.get(position);
        holder.binding.nameText.setText(item.name);
        holder.binding.metaText.setText(
                item.ext + " · " + FontRepository.formatSize(item.size) + " · "
                        + FontRepository.categoryLabel(context, item.category));
        Typeface typeface = FontTypefaces.get(context, item.assetPath);
        holder.binding.previewText.setTypeface(typeface != null ? typeface : Typeface.DEFAULT);
        holder.binding.previewText.setText(R.string.preview_sample_short);
        holder.itemView.setOnClickListener(v -> listener.onFontClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        final ItemFontBinding binding;

        ViewHolder(ItemFontBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
