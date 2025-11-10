package com.example.dbapp;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private Button foodBtn;
    private Button clothesBtn;
    private Button toysBtn;
    private DBHelper helper;
    private SQLiteDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        helper = new DBHelper(this);
        try {
            database = helper.getWritableDatabase();
        } catch (Exception e){
            e.printStackTrace();
        }

        listView = findViewById(R.id.productsListView);

        foodBtn = findViewById(R.id.btnFood);
        clothesBtn = findViewById(R.id.btnClothes);
        toysBtn = findViewById(R.id.btnToys);

        foodBtn.setOnClickListener(v -> {
            loadProductsByCategory(1);
        });

        clothesBtn.setOnClickListener(v -> {
            loadProductsByCategory(2);
        });

        toysBtn.setOnClickListener(v -> {
            loadProductsByCategory(3);
        });
    }

    private void loadProductsByCategory(Integer categoryId){
        ArrayList<HashMap<String, String >> products = new ArrayList<>();

        HashMap <String, String> product;
        Cursor cursor = database.rawQuery(
                "SELECT * FROM products WHERE category_id = ?",
                new String[]{String.valueOf(categoryId)}
        );

        cursor.moveToFirst();

        while (!cursor.isAfterLast()){
            product = new HashMap<>();
            product.put("name", cursor.getString(1));
            product.put("description", cursor.getString(2));
            product.put("price", cursor.getString(3));
            products.add(product);
            cursor.moveToNext();
        }
        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                products, R.layout.item_product,
                new String[]{"name", "description", "price"},
                new int[]{R.id.productName, R.id.productDescription, R.id.productPrice}
        );
        listView.setAdapter(adapter);

    }
}