package pl.pg.foodserver;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Produkt spożywczy = jeden wiersz w tabeli "products" w bazie danych.
// Wartości odżywcze są podane na 100 g. Gramatura (weight) dotyczy całego opakowania.
@Entity
@Table(name = "products")
public class Product {

    @Id
    private String barcode;      // kod kreskowy (8 lub 13 cyfr) - klucz główny

    private String name;         // nazwa (wymagana)
    private String brand;        // marka (może być pusta)
    private Double kcal;         // kalorie (wymagane)
    private Double protein;      // białko (wymagane)
    private Double fat;          // tłuszcz (wymagany)
    private Double carbohydrates;// węglowodany (wymagane)
    private Double sugars;       // cukry (może być puste)
    private Double salt;         // sól (może być pusta)
    private Double weight;       // gramatura opakowania w g (może być pusta)

    @Column(length = 1000)
    private String imageUrl;     // link do zdjęcia (może być pusty)

    public Product() {
    }

    public Product(String barcode, String name, String brand, Double kcal, Double protein,
                   Double fat, Double carbohydrates, Double sugars, Double salt) {
        this.barcode = barcode;
        this.name = name;
        this.brand = brand;
        this.kcal = kcal;
        this.protein = protein;
        this.fat = fat;
        this.carbohydrates = carbohydrates;
        this.sugars = sugars;
        this.salt = salt;
    }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public Double getKcal() { return kcal; }
    public void setKcal(Double kcal) { this.kcal = kcal; }

    public Double getProtein() { return protein; }
    public void setProtein(Double protein) { this.protein = protein; }

    public Double getFat() { return fat; }
    public void setFat(Double fat) { this.fat = fat; }

    public Double getCarbohydrates() { return carbohydrates; }
    public void setCarbohydrates(Double carbohydrates) { this.carbohydrates = carbohydrates; }

    public Double getSugars() { return sugars; }
    public void setSugars(Double sugars) { this.sugars = sugars; }

    public Double getSalt() { return salt; }
    public void setSalt(Double salt) { this.salt = salt; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}