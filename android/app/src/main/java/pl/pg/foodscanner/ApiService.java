package pl.pg.foodscanner;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

// Endpointy serwera. Retrofit sam pisze kod, który wysyła te zapytania.
public interface ApiService {

    @GET("api/products")
    Call<List<Product>> getAllProducts();

    @GET("api/products/{barcode}")
    Call<Product> getProduct(@Path("barcode") String barcode);

    @POST("api/products")
    Call<Product> addProduct(@Body Product product);

    // zdjęcie produktu zrobione aparatem (multipart, pole "file")
    @Multipart
    @POST("api/products/{barcode}/image")
    Call<Product> uploadImage(@Path("barcode") String barcode, @Part MultipartBody.Part file);
}