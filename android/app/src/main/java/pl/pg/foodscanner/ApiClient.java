package pl.pg.foodscanner;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Adres serwera:
    //   emulator: http://10.0.2.2:8080/      (10.0.2.2 = Twój komputer)
    //   telefon:  http://192.168.x.x:8080/   (IP komputera z "ipconfig", to samo Wi-Fi)
    private static final String SERVER_URL = "http://10.195.192.65:8080/";

    public static ApiService getApi() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(SERVER_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        return retrofit.create(ApiService.class);
    }
}
