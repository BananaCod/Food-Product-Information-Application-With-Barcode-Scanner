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

    private EditText editBarcode, editName, editBrand, editWeight, editKcal, editProtein,
            editFat, editCarbohydrates, editSugars, editSalt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        editBarcode = findViewById(R.id.editBarcode);
        editName = findViewById(R.id.editName);
        editBrand = findViewById(R.id.editBrand);
        editWeight = findViewById(R.id.editWeight);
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

    private double parse(EditText field) {
        return Double.parseDouble(field.getText().toString().trim().replace(',', '.'));
    }

    private void save() {
        Product product = new Product();
        try {
            product.barcode = editBarcode.getText().toString().trim();
            product.name = editName.getText().toString().trim();
            product.brand = editBrand.getText().toString().trim();
            product.kcal = parse(editKcal);
            product.protein = parse(editProtein);
            product.fat = parse(editFat);
            product.carbohydrates = parse(editCarbohydrates);
            product.sugars = parse(editSugars);
            product.salt = parse(editSalt);

            // gramatura jest opcjonalna
            String weight = editWeight.getText().toString().trim();
            product.weight = weight.isEmpty() ? null : Double.parseDouble(weight.replace(',', '.'));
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