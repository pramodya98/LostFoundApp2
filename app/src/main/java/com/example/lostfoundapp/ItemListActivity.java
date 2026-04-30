package com.example.lostfoundapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ItemListActivity extends AppCompatActivity {

    ListView listView;
    Spinner spinnerFilter;
    DatabaseHelper dbHelper;

    ArrayList<String> itemList;
    ArrayList<Integer> idList; // to track item IDs

    String[] categories = {
            "All",
            "Electronics",
            "Pets",
            "Wallets",
            "Keys",
            "Bags",
            "Documents",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_list);

        listView = findViewById(R.id.listViewItems);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        dbHelper = new DatabaseHelper(this);

        // Spinner setup
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(spinnerAdapter);

        loadData("All");

        // Filter change
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                String selectedCategory = categories[position];
                loadData(selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Delete item on click
        listView.setOnItemClickListener((parent, view, position, id) -> {
            int itemId = idList.get(position);

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.delete("adverts", "id=?", new String[]{String.valueOf(itemId)});

            loadData(spinnerFilter.getSelectedItem().toString());
        });
    }

    private void loadData(String categoryFilter) {
        itemList = new ArrayList<>();
        idList = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        if (categoryFilter.equals("All")) {
            cursor = db.rawQuery("SELECT * FROM adverts", null);
        } else {
            cursor = db.rawQuery(
                    "SELECT * FROM adverts WHERE category = ?",
                    new String[]{categoryFilter}
            );
        }

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String type = cursor.getString(1);
                String name = cursor.getString(2);
                String category = cursor.getString(7);
                String date = cursor.getString(5);

                String item = type + " - " + name + " (" + category + ") - " + date;

                itemList.add(item);
                idList.add(id);

            } while (cursor.moveToNext());
        }

        cursor.close();

        ArrayAdapter<String> listAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                itemList
        );

        listView.setAdapter(listAdapter);
    }
}