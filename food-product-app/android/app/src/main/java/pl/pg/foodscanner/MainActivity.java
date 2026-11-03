package pl.pg.foodscanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Ekran główny: skanowanie kodu, ręczne wpisanie kodu i adres serwera.
public class MainActivity extends AppCompatActivity {

    private EditText editBarcode;
    private EditText editServer;

    // Uruchamia skaner z biblioteki ZXing i odbiera zeskanowany kod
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
        editServer = findViewById(R.id.editServer);
        Button buttonScan = findViewById(R.id.buttonScan);
        Button buttonSearch = findViewById(R.id.buttonSearch);
        Button buttonSaveServer = findViewById(R.id.buttonSaveServer);

        // wczytanie zapisanego adresu serwera
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        ApiClient.serverUrl = prefs.getString("server", ApiClient.serverUrl);
        editServer.setText(ApiClient.serverUrl);

        buttonScan.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setDesiredBarcodeFormats(ScanOptions.PRODUCT_CODE_TYPES); // EAN-8, EAN-13
            options.setPrompt("Skieruj aparat na kod kreskowy");
            scanner.launch(options);
        });

        buttonSearch.setOnClickListener(v -> {
            String code = editBarcode.getText().toString().trim();
            if (!code.matches("\\d{8}|\\d{13}")) {
                editBarcode.setError("Kod musi mieć 8 lub 13 cyfr");
                return;
            }
            findProduct(code);
        });

        buttonSaveServer.setOnClickListener(v -> {
            String url = editServer.getText().toString().trim();
            if (!url.startsWith("http://")) {
                editServer.setError("Adres musi zaczynać się od http://");
                return;
            }
            if (!url.endsWith("/")) {
                url = url + "/";
            }
            ApiClient.serverUrl = url;
            prefs.edit().putString("server", url).apply();
            editServer.setText(url);
            Toast.makeText(this, "Zapisano adres serwera", Toast.LENGTH_SHORT).show();
        });
    }

    // GET /api/products/{kod}
    private void findProduct(String barcode) {
        ApiClient.getApi().getProduct(barcode).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.code() == 200) {
                    Intent intent = new Intent(MainActivity.this, ProductActivity.class);
                    intent.putExtra("product", response.body());
                    startActivity(intent);
                } else if (response.code() == 404) {
                    askToAddProduct(barcode);
                } else {
                    showMessage("Błąd serwera (kod " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                showMessage("Brak połączenia z serwerem. Sprawdź adres serwera i Wi-Fi.");
            }
        });
    }

    private void askToAddProduct(String barcode) {
        new AlertDialog.Builder(this)
                .setTitle("Nie znaleziono produktu")
                .setMessage("Produktu o kodzie " + barcode + " nie ma w bazie. Czy chcesz go dodać?")
                .setPositiveButton("Dodaj produkt", (dialog, which) -> {
                    Intent intent = new Intent(this, AddProductActivity.class);
                    intent.putExtra("barcode", barcode);
                    startActivity(intent);
                })
                .setNegativeButton("Anuluj", null)
                .show();
    }

    private void showMessage(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Błąd")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
