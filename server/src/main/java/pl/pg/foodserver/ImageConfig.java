package pl.pg.foodserver;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class ImageConfig implements WebMvcConfigurer {

    public static final Path IMAGE_DIR = Path.of("data", "images").toAbsolutePath();

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        try {
            Files.createDirectories(IMAGE_DIR);
        } catch (IOException e) {
            throw new IllegalStateException("Nie można utworzyć katalogu na zdjęcia", e);
        }
        registry.addResourceHandler("/images/**")
                .addResourceLocations(IMAGE_DIR.toUri().toString());
    }
}