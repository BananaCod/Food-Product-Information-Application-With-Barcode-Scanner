package pl.pg.foodscanner;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.Locale;

// Ekran koszyka: lista produktów ze zdjęciem, edycją gramatury i sumą wartości odżywczych.
public class BasketActivity extends AppCompatActivity {

    private LinearLayout container;
    private TextView textTotals;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_basket);

        container = findViewById(R.id.listContainer);
        textTotals = findViewById(R.id.textTotals);

        findViewById(R.id.buttonClear).setOnClickListener(v -> {
            Basket.clear();
            render();
        });
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());

        render();
    }

    private void render() {
        container.removeAllViews();
        if (Basket.getItems().isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Koszyk jest pusty");
            container.addView(empty);
        }
        for (Basket.Item item : new ArrayList<>(Basket.getItems())) {
            container.addView(createRow(item));
        }
        updateTotals();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private View createRow(Basket.Item item) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(4), 0, dp(4));

        // miniatura produktu
        ImageView image = new ImageView(this);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(dp(56), dp(56));
        imageParams.setMarginEnd(dp(12));
        image.setLayoutParams(imageParams);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (item.product.imageUrl != null && !item.product.imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(item.product.imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(image);
        } else {
            image.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        row.addView(image);

        TextView name = new TextView(this);
        name.setText(item.product.name);
        row.addView(name, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        EditText grams = new EditText(this);
        grams.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        grams.setEms(5);
        grams.setText(String.format(Locale.US, "%.0f", item.grams));
        // listener dodajemy po ustawieniu tekstu, żeby nie odpalił się przy starcie
        grams.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    item.grams = Double.parseDouble(s.toString().replace(',', '.'));
                } catch (NumberFormatException e) {
                    item.grams = 0;
                }
                updateTotals();
            }
        });
        row.addView(grams);

        TextView unit = new TextView(this);
        unit.setText(" g ");
        row.addView(unit);

        Button remove = new Button(this);
        remove.setText("Usuń");
        remove.setOnClickListener(v -> {
            Basket.getItems().remove(item);
            render();
        });
        row.addView(remove);

        return row;
    }

    private void updateTotals() {
        double grams = 0, kcal = 0, protein = 0, fat = 0, carbs = 0, sugars = 0, salt = 0;
        for (Basket.Item i : Basket.getItems()) {
            Product p = i.product;
            grams += i.grams;
            kcal += Basket.calc(p.kcal, i.grams);
            protein += Basket.calc(p.protein, i.grams);
            fat += Basket.calc(p.fat, i.grams);
            carbs += Basket.calc(p.carbohydrates, i.grams);
            sugars += Basket.calc(p.sugars, i.grams);
            salt += Basket.calc(p.salt, i.grams);
        }
        textTotals.setText(String.format(Locale.getDefault(),
                "Razem (%.0f g):\n"
                        + "Wartość energetyczna: %.0f kcal\n"
                        + "Białko: %.1f g\n"
                        + "Tłuszcz: %.1f g\n"
                        + "Węglowodany: %.1f g (w tym cukry %.1f g)\n"
                        + "Sól: %.2f g",
                grams, kcal, protein, fat, carbs, sugars, salt));
    }
}