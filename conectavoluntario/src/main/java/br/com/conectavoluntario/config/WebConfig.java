package br.com.conectavoluntario.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
/** Libera chamadas do frontend local para a API. */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOriginPatterns("*")
            .allowedMethods("GET","POST","PATCH","PUT","DELETE","OPTIONS").allowedHeaders("*");
    }
}
