package com.avance_3_marco_refulio.crud.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AccesoInterceptor accesoInterceptor;

    public WebConfig(AccesoInterceptor accesoInterceptor) {
        this.accesoInterceptor = accesoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(accesoInterceptor)
                .addPathPatterns("/**")
                // lo que queda libre: el login, los estilos, las imagenes y las pantallas publicas de la carta
                .excludePathPatterns("/login", "/registro", "/logout", "/error", "/css/**", "/img/**", "/js/**",
                        "/*.css", "/*.js", "/*.html", "/favicon.ico");
    }
}
