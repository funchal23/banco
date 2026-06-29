package com.lucasfunchal.contacorrente.infraestrutura.web;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ProblemDetail;

@Configuration
public class ConfiguracaoJackson {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer problemDetailSemType() {
        return builder -> builder.mixIn(ProblemDetail.class, SemTypeMixin.class);
    }

    @JsonIgnoreProperties("type")
    interface SemTypeMixin {}
}
