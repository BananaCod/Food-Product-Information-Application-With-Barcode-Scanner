package pl.pg.foodscanner;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Formularz dodawania produktu (POST /api/products) + opcjonalne zdjęcie z aparatu
public class AddProductActivity extends AppCompatActivity {

    private static final int MAX_SIDE = 800; // dłuższy bok zdjęcia po zmniejszeniu (px)

    private EditText editBarcode, editName, editBrand, editWeight, editKcal, editProtein,
            editFat, editCarbohydrates, editSugars, editSalt;
    private ImageView imagePreview;
    private Button buttonSave;

    private File rawFile;     // zdjęcie prosto z aparatu
    private File uploadFile;  // zdjęcie zmniejszone, wysyłane na serwer (null = brak zdjęcia)

    private ActivityResultLauncher<Uri> takePicture;
    private ActivityResultLauncher<String> requestCamera;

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
        imagePreview = findViewById(R.id.imagePreview);
        buttonSave = findViewById(R.id.buttonSave);
        Button buttonPhoto = findViewById(R.id.buttonPhoto);
        Button buttonBack = findViewById(R.id.buttonBack);
        Button buttonBackBottom = findViewById(R.id.buttonBackBottom);

        // kod kreskowy przychodzi z ekranu głównego
        editBarcode.setText(getIntent().getStringExtra("barcode"));

        takePicture = registerForActivityResult(new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success) {
                        preparePhoto();
                    }
                });

        requestCamera = registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        launchCamera();
                    } else {
                        Toast.makeText(this, "Brak zgody na użycie aparatu", Toast.LENGTH_LONG).show();
                    }
                });

        buttonPhoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                requestCamera.launch(Manifest.permission.CAMERA);
            }
        });

        buttonSave.setOnClickListener(v -> save());
        buttonBack.setOnClickListener(v -> finish());
        buttonBackBottom.setOnClickListener(v -> finish());
    }

    private void launchCamera() {
        try {
            File dir = new File(getCacheDir(), "photos");
            dir.mkdirs();
            rawFile = new File(dir, "raw.jpg");
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", rawFile);
            takePicture.launch(uri);
        } catch (Exception e) {
            Toast.makeText(this, "Nie można uruchomić aparatu", Toast.LENGTH_LONG).show();
        }
    }

    // Zmniejsza zdjęcie, naprawia obrót (EXIF) i zapisuje jako JPEG do wysłania
    private void preparePhoto() {
        try {
            String path = rawFile.getAbsolutePath();

            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            int sample = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / sample > MAX_SIDE * 2) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bitmap = BitmapFactory.decodeFile(path, opts);
            if (bitmap == null) {
                throw new IOException("Nie udało się odczytać zdjęcia");
            }

            int orientation = new ExifInterface(path)
                    .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int degrees = 0;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) degrees = 90;
            else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) degrees = 180;
            else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) degrees = 270;

            float scale = Math.min(1f, (float) MAX_SIDE / Math.max(bitmap.getWidth(), bitmap.getHeight()));
            Matrix matrix = new Matrix();
            matrix.postRotate(degrees);
            matrix.postScale(scale, scale);
            Bitmap result = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);

            File out = new File(rawFile.getParentFile(), "upload.jpg");
            try (FileOutputStream stream = new FileOutputStream(out)) {
                result.compress(Bitmap.CompressFormat.JPEG, 85, stream);
            }
            uploadFile = out;
            imagePreview.setImageBitmap(result);
            imagePreview.setVisibility(ImageView.VISIBLE);
        } catch (IOException e) {
            uploadFile = null;
            Toast.makeText(this, "Nie udało się przetworzyć zdjęcia", Toast.LENGTH_LONG).show();
        }
    }

    private void save() {
        Product product = new Product();
        try {
            product.barcode = editBarcode.getText().toString().trim();
            product.name = editName.getText().toString().trim();
            product.brand = editBrand.getText().toString().trim();
            String weight = editWeight.getText().toString().trim();
            if (!weight.isEmpty()) {
                product.weight = Double.parseDouble(weight);
            }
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

        buttonSave.setEnabled(false); // żeby nie wysłać dwa razy

        ApiClient.getApi().addProduct(product).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.code() == 201) {
                    if (uploadFile != null) {
                        uploadPhoto(product.barcode);
                    } else {
                        Toast.makeText(AddProductActivity.this, "Dodano produkt", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                } else if (response.code() == 409) {
                    buttonSave.setEnabled(true);
                    Toast.makeText(AddProductActivity.this, "Ten produkt już jest w bazie", Toast.LENGTH_LONG).show();
                } else {
                    buttonSave.setEnabled(true);
                    Toast.makeText(AddProductActivity.this, "Niepoprawne dane", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                buttonSave.setEnabled(true);
                Toast.makeText(AddProductActivity.this, "Brak połączenia z serwerem", Toast.LENGTH_LONG).show();
            }
        });
    }

    // Wysyła zdjęcie na serwer po tym, jak produkt został zapisany
    private void uploadPhoto(String barcode) {
        RequestBody body = RequestBody.create(uploadFile, MediaType.parse("image/jpeg"));
        MultipartBody.Part part = MultipartBody.Part.createFormData("file", barcode + ".jpg", body);

        ApiClient.getApi().uploadImage(barcode, part).enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                String message = response.isSuccessful()
                        ? "Dodano produkt ze zdjęciem"
                        : "Dodano produkt, ale zdjęcia nie udało się zapisać";
                Toast.makeText(AddProductActivity.this, message, Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                Toast.makeText(AddProductActivity.this,
                        "Dodano produkt, ale zdjęcia nie udało się wysłać", Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
}