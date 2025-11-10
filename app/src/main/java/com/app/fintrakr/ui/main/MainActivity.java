package com.app.fintrakr.ui.main;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.fintrakr.R;
import com.app.fintrakr.data.FinTrakrDbHelper;
import com.app.fintrakr.model.Transaction;
import com.app.fintrakr.ui.add.AddTransactionActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvBalance;
    private RecyclerView rvTransactions;
    private ImageButton fabAdd;
    private Spinner spinnerFilter;

    private FinTrakrDbHelper dbHelper;
    private TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvBalance = findViewById(R.id.tvBalance);
        rvTransactions = findViewById(R.id.rvTransactions);
        fabAdd = findViewById(R.id.fabAdd);
        spinnerFilter = findViewById(R.id.spinnerFilter); // Adicione o Spinner no XML

        dbHelper = new FinTrakrDbHelper(this);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddTransactionActivity.class)));

        setupSpinner();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactionsFiltered(getSelectedPeriod());
    }

    private void setupSpinner() {
        String[] periods = {"Último dia", "Última semana", "Último mês", "Todas"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, periods);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(spinnerAdapter);

        spinnerFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                loadTransactionsFiltered(getSelectedPeriod());
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupRecyclerView() {
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(new ArrayList<>(), transaction -> {
            dbHelper.deleteTransaction(transaction.getId());
            loadTransactionsFiltered(getSelectedPeriod());
        });
        rvTransactions.setAdapter(adapter);
    }

    private void loadTransactionsFiltered(String period) {
        List<Transaction> all = dbHelper.getAllTransactions();
        List<Transaction> filtered = new ArrayList<>();
        Calendar now = Calendar.getInstance();

        for (Transaction t : all) {
            Calendar transactionTime = Calendar.getInstance();
            transactionTime.setTimeInMillis(t.getDate());

            boolean include = false;
            switch (period) {
                case "day":
                    include = now.get(Calendar.YEAR) == transactionTime.get(Calendar.YEAR) &&
                            now.get(Calendar.DAY_OF_YEAR) == transactionTime.get(Calendar.DAY_OF_YEAR);
                    break;
                case "week":
                    include = now.get(Calendar.YEAR) == transactionTime.get(Calendar.YEAR) &&
                            now.get(Calendar.WEEK_OF_YEAR) == transactionTime.get(Calendar.WEEK_OF_YEAR);
                    break;
                case "month":
                    include = now.get(Calendar.YEAR) == transactionTime.get(Calendar.YEAR) &&
                            now.get(Calendar.MONTH) == transactionTime.get(Calendar.MONTH);
                    break;
                case "all":
                    include = true;
                    break;
            }

            if (include) filtered.add(t);
        }

        adapter.updateList(filtered);
        updateBalance(filtered);
    }

    private void updateBalance(List<Transaction> transactions) {
        double balance = 0;
        for (Transaction t : transactions) {
            if (t.getType().equals("entrada")) balance += t.getAmount();
            else balance -= t.getAmount();
        }
        tvBalance.setText("R$ " + String.format("%.2f", balance));
    }

    private String getSelectedPeriod() {
        int pos = spinnerFilter.getSelectedItemPosition();
        switch (pos) {
            case 0: return "day";
            case 1: return "week";
            case 2: return "month";
            default: return "all";
        }
    }
}
