package pl.pg.foodscanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Formularz produktu.
//   dodawanie nowego produktu -> POST /api/products
//   poprawianie produktu      -> PUT  /api/products/{kod}
public class AddProductActivity extends AppCompatActivity {

    private EditText editBarcode, editName, editBrand, editKcal, editProtein,
            editFat, editCarbohydrates, editSugars, editSalt;

    private boolean editMode = false; // true = poprawiamy istniejący produkt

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

        Product product = (Product) getIntent().getSerializableExtra("product");
        if (product != null) {
            // tryb poprawiania - wpisujemy obecne dane do pól
            editMode = true;
            setTitle("Popraw produkt");
            editBarcode.setText(product.barcode);
            editBarcode.setEnabled(false); // kodu nie zmieniamy
            editName.setText(product.name);
            editBrand.setText(product.brand);
            editKcal.setText(toText(product.kcal));
            editProtein.setText(toText(product.protein));
            editFat.setText(toText(product.fat));
            editCarbohydrates.setText(toText(product.carbohydrates));
            editSugars.setText(toText(product.sugars));
            editSalt.setText(toText(product.salt));
        } else {
            // tryb dodawania - kod przychodzi z ekranu głównego
            setTitle("Dodaj produkt");
            editBarcode.setText(getIntent().getStringExtra("barcode"));
        }

        buttonSave.setOnClickListener(v -> save());
    }

    private void save() {
        // 1. sprawdzenie danych w formularzu
        String barcode = editBarcode.getText().toString().trim();
        String name = editName.getText().toString().trim();

        if (!barcode.matches("\\d{8}|\\d{13}")) {
            editBarcode.setError("Kod musi mieć 8 lub 13 cyfr");
            return;
        }
        if (name.isEmpty()) {
            editName.setError("Podaj nazwę");
            return;
        }
        if (isEmpty(editKcal) || isEmpty(editProtein) || isEmpty(editFat) || isEmpty(editCarbohydrates)) {
            Toast.makeText(this, "Uzupełnij kalorie, białko, tłuszcz i węglowodany", Toast.LENGTH_LONG).show();
            return;
        }

        // 2. budujemy obiekt produktu
        Product product = new Product();
        product.barcode = barcode;
        product.name = name;
        product.brand = editBrand.getText().toString().trim();
        try {
            product.kcal = readNumber(editKcal);
            product.protein = readNumber(editProtein);
            product.fat = readNumber(editFat);
            product.carbohydrates = readNumber(editCarbohydrates);
            product.sugars = readNumber(editSugars);
            product.salt = readNumber(editSalt);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Wpisz poprawne liczby", Toast.LENGTH_LONG).show();
            return;
        }

        // 3. wysyłamy na serwer (POST albo PUT)
        Call<Product> call;
        if (editMode) {
            call = ApiClient.getApi().updateProduct(barcode, product);
        } else {
            call = ApiClient.getApi().addProduct(product);
        }

        call.enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.code() == 200 || response.code() == 201) {
                    Toast.makeText(AddProductActivity.this, "Zapisano produkt", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(AddProductActivity.this, ProductActivity.class);
                    intent.putExtra("product", response.body());
                    startActivity(intent);
                    finish();
                } else if (response.code() == 409) {
                    showMessage("Produkt o tym kodzie już jest w bazie.");
                } else if (response.code() == 400) {
                    showMessage("Serwer odrzucił dane. Sprawdź, czy wartości nie są ujemne.");
                } else {
                    showMessage("Błąd serwera (kod " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                showMessage("Brak połączenia z serwerem.");
            }
        });
    }

    private boolean isEmpty(EditText edit) {
        return edit.getText().toString().trim().isEmpty();
    }

    // Zamienia tekst z pola na liczbę (przecinek też działa). Puste pole = null.
    private Double readNumber(EditText edit) {
        String text = edit.getText().toString().trim().replace(',', '.');
        if (text.isEmpty()) {
            return null;
        }
        return Double.parseDouble(text);
    }

    private String toText(Double value) {
        if (value == null) {
            return "";
        }
        return String.valueOf(value);
    }

    private void showMessage(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Nie udało się zapisać")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
