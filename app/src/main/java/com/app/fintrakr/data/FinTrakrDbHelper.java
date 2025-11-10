package com.app.fintrakr.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

import com.app.fintrakr.model.Transaction;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class FinTrakrDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fintrakr.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TRANSACTIONS = "transactions";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_AMOUNT = "amount";
    private static final String COLUMN_TYPE = "type";
    private static final String COLUMN_DATE = "date";

    public FinTrakrDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITLE + " TEXT,"
                + COLUMN_AMOUNT + " REAL,"
                + COLUMN_TYPE + " TEXT,"
                + COLUMN_DATE + " INTEGER"
                + ")";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    // Adicionar transação
    public long addTransaction(Transaction t) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, t.getTitle());
        values.put(COLUMN_AMOUNT, t.getAmount());
        values.put(COLUMN_TYPE, t.getType());
        values.put(COLUMN_DATE, t.getDate());
        long id = db.insert(TABLE_TRANSACTIONS, null, values);
        db.close();
        return id;
    }

    // Listar todas as transações
    public List<Transaction> getAllTransactions() {
        return getTransactionsBetween(0, System.currentTimeMillis());
    }

    // Deletar transação
    public void deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRANSACTIONS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Calcular saldo total
    public double getBalance() {
        double balance = 0;
        List<Transaction> transactions = getAllTransactions();
        for (Transaction t : transactions) {
            if (t.getType().equals("entrada")) balance += t.getAmount();
            else balance -= t.getAmount();
        }
        return balance;
    }

    // --- FILTROS POR PERÍODO ---

    private List<Transaction> getTransactionsBetween(long startMillis, long endMillis) {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_TRANSACTIONS +
                " WHERE " + COLUMN_DATE + " BETWEEN ? AND ?" +
                " ORDER BY " + COLUMN_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(startMillis), String.valueOf(endMillis)});

        if (cursor.moveToFirst()) {
            do {
                Transaction t = new Transaction(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                );
                transactions.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return transactions;
    }

    public List<Transaction> getTransactionsLastDay() {
        long now = System.currentTimeMillis();
        long oneDayAgo = now - 24L * 60 * 60 * 1000;
        return getTransactionsBetween(oneDayAgo, now);
    }

    public List<Transaction> getTransactionsLastWeek() {
        long now = System.currentTimeMillis();
        long oneWeekAgo = now - 7L * 24 * 60 * 60 * 1000;
        return getTransactionsBetween(oneWeekAgo, now);
    }

    public List<Transaction> getTransactionsLastMonth() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        long oneMonthAgo = cal.getTimeInMillis();
        long now = System.currentTimeMillis();
        return getTransactionsBetween(oneMonthAgo, now);
    }
}
