package pl.pg.foodscanner;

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

        // produkt przekazany z poprzedniego ekranu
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
        textBrand.setText(product.brand);
        textBarcode.setText("Kod: " + product.barcode);
        textKcal.setText(product.kcal + " kcal");
        textProtein.setText(product.protein + " g");
        textFat.setText(product.fat + " g");
        textCarbohydrates.setText(product.carbohydrates + " g");
        textSugars.setText(product.sugars + " g");
        textSalt.setText(product.salt + " g");

        Button buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());
    }
}
