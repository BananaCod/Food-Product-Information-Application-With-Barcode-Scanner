package pl.pg.foodscanner;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

// Endpointy serwera. Retrofit sam pisze kod, który wysyła te zapytania.
public interface ApiService {

    @GET("api/products")
    Call<List<Product>> getAllProducts();

    @GET("api/products/{barcode}")
    Call<Product> getProduct(@Path("barcode") String barcode);

    @POST("api/products")
    Call<Product> addProduct(@Body Product product);
}
