package org.datarize.show_reservation.presentation.view;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns(
                        "/shows/*/queue",
                        "/shows/*/seats",
                        "/shows/*/checkout",
                        "/reservations/**",
                        "/my/**"
                )
                .excludePathPatterns(
                        "/",
                        "/user/**",
                        "/shows",
                        "/api/**",
                        "/css/**",
                        "/js/**",
                        "/error"
                );
    }
}
