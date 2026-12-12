package com.example.socialapp.config;
import org.springframework.beans.factory.annotation.Value; import org.springframework.context.annotation.Configuration; import org.springframework.web.servlet.config.annotation.*;
import java.nio.file.Paths;
@Configuration public class UploadConfig implements WebMvcConfigurer {
 @Value("${app.uploads.dir}") String dir;
 @Override public void addResourceHandlers(ResourceHandlerRegistry r){String location=Paths.get(dir).toAbsolutePath().normalize().toUri().toString();r.addResourceHandler("/uploads/**").addResourceLocations(location);}
}
