package pl.pg.foodscanner;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

// Ekran z danymi produktu (wartości na 100 g), zdjęciem i dodawaniem do koszyka.
public class ProductActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        // produkt przekazany z poprzedniego ekranu
        Product product = (Product) getIntent().getSerializableExtra("product");

        ImageView imageProduct = findViewById(R.id.imageProduct);
        TextView textName = findViewById(R.id.textName);
        TextView textBrand = findViewById(R.id.textBrand);
        TextView textBarcode = findViewById(R.id.textBarcode);
        TextView textWeight = findViewById(R.id.textWeight);
        TextView textKcal = findViewById(R.id.textKcal);
        TextView textProtein = findViewById(R.id.textProtein);
        TextView textFat = findViewById(R.id.textFat);
        TextView textCarbohydrates = findViewById(R.id.textCarbohydrates);
        TextView textSugars = findViewById(R.id.textSugars);
        TextView textSalt = findViewById(R.id.textSalt);

        // zdjęcie jest zawsze widoczne; gdy produkt go nie ma, pokazujemy ikonę zastępczą
        imageProduct.setVisibility(View.VISIBLE);
        if (product.imageUrl != null && !product.imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(product.imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(imageProduct);
        } else {
            imageProduct.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        textName.setText(product.name);
        textBrand.setText(product.brand);
        textBarcode.setText("Kod: " + product.barcode);
        if (product.weight != null && product.weight > 0) {
            textWeight.setText("Gramatura opakowania: " + formatGrams(product.weight) + " g");
        } else {
            textWeight.setText("Gramatura opakowania: brak danych");
        }
        textKcal.setText(show(product.kcal) + " kcal");
        textProtein.setText(show(product.protein) + " g");
        textFat.setText(show(product.fat) + " g");
        textCarbohydrates.setText(show(product.carbohydrates) + " g");
        textSugars.setText(show(product.sugars) + " g");
        textSalt.setText(show(product.salt) + " g");

        Button buttonAddToBasket = findViewById(R.id.buttonAddToBasket);
        buttonAddToBasket.setOnClickListener(v -> askGrams(product));

        Button buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());
    }

    // Pytamy o gramaturę. Domyślnie: cały produkt (weight), a gdy brak danych 100 g.
    private void askGrams(Product product) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        double def = (product.weight != null && product.weight > 0) ? product.weight : 100;
        input.setText(formatGrams(def));

        new AlertDialog.Builder(this)
                .setTitle("Ile gramów?")
                .setView(input)
                .setPositiveButton("Dodaj", (dialog, which) -> {
                    try {
                        double grams = Double.parseDouble(input.getText().toString().replace(',', '.'));
                        if (grams <= 0) {
                            throw new NumberFormatException();
                        }
                        Basket.add(product, grams);
                        Toast.makeText(this, "Dodano do koszyka", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Podaj poprawną gramaturę", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Anuluj", null)
                .show();
    }

    private String show(Double value) {
        return value == null ? "-" : String.valueOf(value);
    }

    private String formatGrams(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}