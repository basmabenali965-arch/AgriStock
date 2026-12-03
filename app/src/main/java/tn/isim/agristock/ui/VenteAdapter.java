package tn.isim.agristock.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.agristock.R;
import tn.isim.agristock.data.entity.Vente;
import tn.isim.agristock.databinding.ItemVenteBinding;
import tn.isim.agristock.util.CalcUtil;
import tn.isim.agristock.util.Formats;

public class VenteAdapter extends ListAdapter<Vente, VenteAdapter.VH> {

    public interface OnVenteClickListener {
        void onCall(Vente vente);

        void onDelete(Vente vente);
    }

    private static final DiffUtil.ItemCallback<Vente> DIFF = new DiffUtil.ItemCallback<Vente>() {
        @Override
        public boolean areItemsTheSame(@NonNull Vente a, @NonNull Vente b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Vente a, @NonNull Vente b) {
            return a.quantite == b.quantite
                    && a.prixUnitaire == b.prixUnitaire
                    && a.date == b.date
                    && Objects.equals(a.client, b.client)
                    && Objects.equals(a.telephone, b.telephone);
        }
    };

    private final OnVenteClickListener listener;

    public VenteAdapter(OnVenteClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemVenteBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class VH extends RecyclerView.ViewHolder {
        private final ItemVenteBinding b;

        VH(ItemVenteBinding binding) {
            super(binding.getRoot());
            b = binding;
        }

        void bind(Vente v, OnVenteClickListener listener) {
            Context c = b.getRoot().getContext();
            boolean hasClient = v.client != null && !v.client.isEmpty();
            boolean hasPhone = v.telephone != null && !v.telephone.isEmpty();
            b.tvClient.setText(hasClient ? v.client : c.getString(R.string.sale_client_none));
            b.tvDate.setText(Formats.date(v.date));
            b.tvDetail.setText(c.getString(R.string.sale_item_qty, v.quantite, v.prixUnitaire));
            b.tvMontant.setText(Formats.money(c, CalcUtil.montant(v)));
            b.btnCall.setVisibility(hasPhone ? View.VISIBLE : View.GONE);
            b.btnCall.setOnClickListener(x -> listener.onCall(v));
            b.btnDelete.setOnClickListener(x -> listener.onDelete(v));
        }
    }
}
