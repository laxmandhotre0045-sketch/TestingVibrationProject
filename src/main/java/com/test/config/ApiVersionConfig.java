package com.test.config;



import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration
public class ApiVersionConfig implements WebMvcConfigurer {
    public @interface API_VERSION {

	}

	public static final String API_VERSION = "/api/v1";
}


