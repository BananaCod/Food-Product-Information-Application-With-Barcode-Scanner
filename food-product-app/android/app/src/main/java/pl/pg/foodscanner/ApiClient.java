package pl.pg.foodscanner;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Adres serwera:
//   emulator:  http://10.0.2.2:8080/     (10.0.2.2 = komputer, na którym działa serwer)
//   telefon:   http://192.168.x.x:8080/  (IP komputera w tej samej sieci Wi-Fi)
public class ApiClient {

    public static String serverUrl = "http://10.0.2.2:8080/";

    public static ApiService getApi() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(serverUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        return retrofit.create(ApiService.class);
    }
}
