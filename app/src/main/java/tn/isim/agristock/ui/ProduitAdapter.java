package tn.isim.agristock.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.agristock.R;
import tn.isim.agristock.data.entity.Produit;
import tn.isim.agristock.databinding.ItemProduitBinding;
import tn.isim.agristock.util.CalcUtil;

public class ProduitAdapter extends ListAdapter<Produit, ProduitAdapter.VH> {

    /** Les clics sont remontés à l'écran via cette interface. */
    public interface OnProduitClickListener {
        void onProduitClick(Produit produit);
    }

    private static final DiffUtil.ItemCallback<Produit> DIFF = new DiffUtil.ItemCallback<Produit>() {
        @Override
        public boolean areItemsTheSame(@NonNull Produit a, @NonNull Produit b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Produit a, @NonNull Produit b) {
            return a.nom.equals(b.nom)
                    && Objects.equals(a.categorie, b.categorie)
                    && a.unite.equals(b.unite)
                    && a.prixUnitaire == b.prixUnitaire
                    && a.stock == b.stock;
        }
    };

    private final OnProduitClickListener listener;

    public ProduitAdapter(OnProduitClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemProduitBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class VH extends RecyclerView.ViewHolder {
        private final ItemProduitBinding b;
        private final ColorStateList defaultStockColor;

        VH(ItemProduitBinding binding) {
            super(binding.getRoot());
            b = binding;
            defaultStockColor = binding.tvStock.getTextColors();
        }

        void bind(Produit p, OnProduitClickListener listener) {
            Context c = b.getRoot().getContext();
            b.tvNom.setText(p.nom);
            b.tvCategorie.setText(p.categorie);
            b.tvCategorie.setVisibility(p.categorie == null || p.categorie.isEmpty() ? View.GONE : View.VISIBLE);
            b.tvPrix.setText(c.getString(R.string.product_price, p.prixUnitaire, p.unite));
            b.tvStock.setText(c.getString(R.string.product_stock, p.stock, p.unite));
            boolean bas = CalcUtil.isStockBas(p.stock);
            b.tvAlerte.setVisibility(bas ? View.VISIBLE : View.GONE);
            if (bas) {
                b.tvStock.setTextColor(ContextCompat.getColor(c, R.color.danger));
            } else {
                b.tvStock.setTextColor(defaultStockColor);
            }
            b.getRoot().setOnClickListener(v -> listener.onProduitClick(p));
        }
    }
}
