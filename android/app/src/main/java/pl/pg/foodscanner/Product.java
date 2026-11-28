package pl.pg.foodscanner;

import java.io.Serializable;

// Produkt - te same pola co na serwerze. Gson sam zamienia JSON <-> obiekt.
// Serializable - żeby można było przekazać produkt do innego ekranu.
public class Product implements Serializable {

    public String barcode;
    public String name;
    public String brand;
    public Double kcal;
    public Double protein;
    public Double fat;
    public Double carbohydrates;
    public Double sugars;
    public Double salt;
    public Double weight;     // gramatura całego opakowania w g (może być null)
    public String imageUrl;   // link do zdjęcia (może być null)
}