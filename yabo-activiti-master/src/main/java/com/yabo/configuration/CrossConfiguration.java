package com.yabo.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CrossConfiguration {
//	@Bean
//	public WebMvcConfigurer corsConfigurer() {
//		return new WebMvcConfigurer() {
//			@Override
//			public void addCorsMappings(CorsRegistry registry) {
//				registry.addMapping("/login/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/user/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/model/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/editor/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/role/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/group/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/permission/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/process/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/task/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//				registry.addMapping("/oauth/**").allowedOrigins("*").allowedHeaders("*").allowedMethods("*");
//			}
//		};
//	}
//	@Bean
//    public CorsFilter corsFilter() {
//        CorsConfiguration corsConfiguration = new CorsConfiguration();
//        corsConfiguration.setAllowCredentials(true);
//        corsConfiguration.addAllowedOrigin("*");
//        corsConfiguration.addAllowedHeader("*");
//        corsConfiguration.addAllowedMethod("*");
////        corsConfiguration.addExposedHeader("head1");
//        //corsConfiguration.addExposedHeader("Location");
//        UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource = new UrlBasedCorsConfigurationSource();
//        urlBasedCorsConfigurationSource.registerCorsConfiguration("/**", corsConfiguration);
//        return new CorsFilter(urlBasedCorsConfigurationSource);
//    }
}
