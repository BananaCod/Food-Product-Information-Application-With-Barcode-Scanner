package pl.pg.foodscanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// Ekran z danymi produktu (wartości na 100 g).
public class ProductActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);
        setTitle("Produkt");

        // produkt przekazany z ekranu głównego
        Product product = (Product) getIntent().getSerializableExtra("product");

        TextView textName = findViewById(R.id.textName);
        TextView textBrand = findViewById(R.id.textBrand);
        TextView textBarcode = findViewById(R.id.textBarcode);
        TextView textKcal = findViewById(R.id.textKcal);
        TextView textProtein = findViewById(R.id.textProtein);
        TextView textFat = findViewById(R.id.textFat);
        TextView textCarbohydrates = findViewById(R.id.textCarbohydrates);
        TextView textSugars = findViewById(R.id.textSugars);
        TextView textSalt = findViewById(R.id.textSalt);

        textName.setText(product.name);
        if (product.brand == null || product.brand.isEmpty()) {
            textBrand.setText("Marka nieznana");
        } else {
            textBrand.setText(product.brand);
        }
        textBarcode.setText("Kod: " + product.barcode);
        textKcal.setText(show(product.kcal, "kcal"));
        textProtein.setText(show(product.protein, "g"));
        textFat.setText(show(product.fat, "g"));
        textCarbohydrates.setText(show(product.carbohydrates, "g"));
        textSugars.setText(show(product.sugars, "g"));
        textSalt.setText(show(product.salt, "g"));

        Button buttonBack = findViewById(R.id.buttonBack);
        Button buttonEdit = findViewById(R.id.buttonEdit);

        buttonBack.setOnClickListener(v -> finish());

        // "Popraw dane" - otwiera formularz z wpisanymi danymi
        buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddProductActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
            finish();
        });
    }

    // np. 6.3 -> "6.3 g", brak wartości -> "brak danych"
    private String show(Double value, String unit) {
        if (value == null) {
            return "brak danych";
        }
        return value + " " + unit;
    }
}
