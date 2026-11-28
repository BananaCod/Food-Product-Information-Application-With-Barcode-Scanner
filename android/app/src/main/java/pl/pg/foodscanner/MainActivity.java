package pl.pg.foodscanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Ekran główny: skanowanie kodu albo wpisanie go ręcznie, przejście do koszyka.
public class MainActivity extends AppCompatActivity {

    private EditText editBarcode;

    // Skaner z biblioteki ZXing - po zeskanowaniu od razu szukamy produktu
    private final ActivityResultLauncher<ScanOptions> scanner =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    editBarcode.setText(result.getContents());
                    findProduct(result.getContents());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editBarcode = findViewById(R.id.editBarcode);
        Button buttonScan = findViewById(R.id.buttonScan);
        Button buttonSearch = findViewById(R.id.buttonSearch);
        Button buttonBasket = findViewById(R.id.buttonBasket);

        buttonScan.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Skieruj aparat na kod kreskowy");
            scanner.launch(options);
        });

        buttonSearch.setOnClickListener(v -> {
            String code = editBarcode.getText().toString().trim();
            findProduct(code);
        });

        buttonBasket.setOnClickListener(v ->
                startActivity(new Intent(this, BasketActivity.class)));
    }

    // Pytamy serwer o produkt: GET /api/products/{kod}
    private void findProduct(String barcode) {
        ApiClient.getApi().getProduct(barcode).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.code() == 200) {
                    // jest w bazie -> pokazujemy dane
                    Intent intent = new Intent(MainActivity.this, ProductActivity.class);
                    intent.putExtra("product", response.body());
                    startActivity(intent);
                } else {
                    // nie ma w bazie -> pytamy, czy dodać
                    askToAddProduct(barcode);
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                showMessage("Brak połączenia z serwerem.");
            }
        });
    }

    private void askToAddProduct(String barcode) {
        new AlertDialog.Builder(this)
                .setTitle("Nie znaleziono produktu")
                .setMessage("Produktu o kodzie " + barcode + " nie ma w bazie. Dodać go?")
                .setPositiveButton("Dodaj", (dialog, which) -> {
                    Intent intent = new Intent(this, AddProductActivity.class);
                    intent.putExtra("barcode", barcode);
                    startActivity(intent);
                })
                .setNegativeButton("Anuluj", null)
                .show();
    }

    private void showMessage(String message) {
        new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}