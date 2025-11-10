package com.app.fintrakr.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.fintrakr.R;
import com.app.fintrakr.data.FinTrakrDbHelper;
import com.app.fintrakr.model.Transaction;
import com.app.fintrakr.ui.add.AddTransactionActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvBalance;
    private RecyclerView rvTransactions;
    private ImageButton fabAdd;

    private FinTrakrDbHelper dbHelper;
    private TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvBalance = findViewById(R.id.tvBalance);
        rvTransactions = findViewById(R.id.rvTransactions);
        fabAdd = findViewById(R.id.fabAdd);

        dbHelper = new FinTrakrDbHelper(this);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddTransactionActivity.class)));

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }

    private void setupRecyclerView(){
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadTransactions(){
        List<Transaction> transactions = dbHelper.getAllTransactions();
        adapter = new TransactionAdapter(transactions);
        rvTransactions.setAdapter(adapter);

        double balance = 0;
        for(Transaction t : transactions){
            if(t.getType().equals("entrada")) balance += t.getAmount();
            else balance -= t.getAmount();
        }
        tvBalance.setText("R$ " + String.format("%.2f", balance));
    }
}
