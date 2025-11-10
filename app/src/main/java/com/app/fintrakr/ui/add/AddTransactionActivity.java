package com.app.fintrakr.ui.add;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.app.fintrakr.R;
import com.app.fintrakr.data.FinTrakrDbHelper;
import com.app.fintrakr.model.Transaction;

public class AddTransactionActivity extends AppCompatActivity {

    private EditText etTitle, etAmount;
    private RadioGroup rgType;
    private RadioButton rbEntrada, rbSaida;
    private Button btnSave;

    private FinTrakrDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        rgType = findViewById(R.id.rgType);
        rbEntrada = findViewById(R.id.rbEntrada);
        rbSaida = findViewById(R.id.rbSaida);
        btnSave = findViewById(R.id.btnSave);

        dbHelper = new FinTrakrDbHelper(this);

        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void saveTransaction(){
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String type = rbEntrada.isChecked() ? "entrada" : "saida";

        if(title.isEmpty() || amountStr.isEmpty()){
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e){
            Toast.makeText(this, "Valor inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        Transaction t = new Transaction(0, title, amount, type, System.currentTimeMillis());
        dbHelper.addTransaction(t);
        Toast.makeText(this, "Transação adicionada", Toast.LENGTH_SHORT).show();
        finish();
    }
}
