package pl.pg.foodscanner;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Formularz dodawania produktu: POST /api/products
public class AddProductActivity extends AppCompatActivity {

    private EditText editBarcode, editName, editBrand, editKcal, editProtein,
            editFat, editCarbohydrates, editSugars, editSalt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        editBarcode = findViewById(R.id.editBarcode);
        editName = findViewById(R.id.editName);
        editBrand = findViewById(R.id.editBrand);
        editKcal = findViewById(R.id.editKcal);
        editProtein = findViewById(R.id.editProtein);
        editFat = findViewById(R.id.editFat);
        editCarbohydrates = findViewById(R.id.editCarbohydrates);
        editSugars = findViewById(R.id.editSugars);
        editSalt = findViewById(R.id.editSalt);
        Button buttonSave = findViewById(R.id.buttonSave);

        // kod kreskowy przychodzi z ekranu głównego
        editBarcode.setText(getIntent().getStringExtra("barcode"));

        buttonSave.setOnClickListener(v -> save());
    }

    private void save() {
        Product product = new Product();
        try {
            product.barcode = editBarcode.getText().toString();
            product.name = editName.getText().toString();
            product.brand = editBrand.getText().toString();
            product.kcal = Double.parseDouble(editKcal.getText().toString());
            product.protein = Double.parseDouble(editProtein.getText().toString());
            product.fat = Double.parseDouble(editFat.getText().toString());
            product.carbohydrates = Double.parseDouble(editCarbohydrates.getText().toString());
            product.sugars = Double.parseDouble(editSugars.getText().toString());
            product.salt = Double.parseDouble(editSalt.getText().toString());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Uzupełnij wszystkie wartości liczbami", Toast.LENGTH_LONG).show();
            return;
        }

        // wysyłamy produkt na serwer
        ApiClient.getApi().addProduct(product).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.code() == 201) {
                    Toast.makeText(AddProductActivity.this, "Dodano produkt", Toast.LENGTH_SHORT).show();
                    finish(); // wracamy do ekranu głównego
                } else if (response.code() == 409) {
                    Toast.makeText(AddProductActivity.this, "Ten produkt już jest w bazie", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(AddProductActivity.this, "Niepoprawne dane", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                Toast.makeText(AddProductActivity.this, "Brak połączenia z serwerem", Toast.LENGTH_LONG).show();
            }
        });
    }
}
