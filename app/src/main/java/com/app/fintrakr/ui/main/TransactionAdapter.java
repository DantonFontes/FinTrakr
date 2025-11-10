package com.app.fintrakr.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.app.fintrakr.R;
import com.app.fintrakr.model.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactionList;
    private OnTransactionDeleteListener deleteListener;

    // Interface para callback de exclusão
    public interface OnTransactionDeleteListener {
        void onTransactionDelete(Transaction transaction);
    }

    public TransactionAdapter(List<Transaction> transactionList, OnTransactionDeleteListener listener) {
        this.transactionList = transactionList;
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction t = transactionList.get(position);

        holder.tvTitle.setText(t.getTitle());
        holder.tvAmount.setText(String.format("%s R$ %.2f",
                t.getType().equals("entrada") ? "+" : "-", t.getAmount()));

        // Cor do valor
        if(t.getType().equals("entrada")){
            holder.tvAmount.setTextColor(0xFF3F51B5); // azul
            holder.viewType.setBackgroundColor(0xFF3F51B5);
        } else {
            holder.tvAmount.setTextColor(0xFFF44336); // vermelho
            holder.viewType.setBackgroundColor(0xFFF44336);
        }

        // Formatar data com hora
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.tvDate.setText(sdf.format(new Date(t.getDate())));

        // Botão de excluir
        holder.btnDelete.setOnClickListener(v -> {
            if(deleteListener != null) {
                deleteListener.onTransactionDelete(t);
            }
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public void updateList(List<Transaction> newList) {
        this.transactionList = newList;
        notifyDataSetChanged();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAmount, tvDate;
        View viewType;
        ImageButton btnDelete;

        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDate = itemView.findViewById(R.id.tvDate);
            viewType = itemView.findViewById(R.id.viewType);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
