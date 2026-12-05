package sa.urtv.tv7;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AppAdapter extends RecyclerView.Adapter<AppAdapter.VH> {

    public interface OnAppClick {
        void onClick(HomeActivity.AppItem item);
    }

    private final List<HomeActivity.AppItem> items;
    private final OnAppClick listener;

    public AppAdapter(List<HomeActivity.AppItem> items, OnAppClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Context ctx = holder.itemView.getContext();
        HomeActivity.AppItem item = items.get(position);
        holder.tvLabel.setText(item.label);
        holder.ivIcon.setImageDrawable(item.icon);
        holder.itemView.setBackground(UiTheme.makeDockCardBg(ctx, holder.itemView.hasFocus()));
        holder.itemView.setOnClickListener(v -> listener.onClick(item));
        holder.itemView.setOnFocusChangeListener((v, hasFocus) -> {
            v.setBackground(UiTheme.makeDockCardBg(v.getContext(), hasFocus));
            v.animate().scaleX(hasFocus ? 1.07f : 1.0f).scaleY(hasFocus ? 1.07f : 1.0f).setDuration(140).start();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvLabel;

        VH(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvLabel = itemView.findViewById(R.id.tvLabel);
        }
    }
}
