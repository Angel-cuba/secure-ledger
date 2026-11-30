package dev.angelaraoz.secureledger.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springdoc.core.customizers.OpenApiCustomizer;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI secureLedgerOpenAPI() {

        return new OpenAPI()
            .info(new Info()
                .title("Secure Ledger API")
                .description(
                    "REST API for secure financial transaction management"
                )
                .version("1.0.0")
            )
            .components(new Components()
                .addSecuritySchemes(
                    "bearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                )
            );
    }

    @Bean
    public OpenApiCustomizer problemDetailCustomizer() {

        return openApi -> {

            ObjectSchema problemDetail = new ObjectSchema();

            problemDetail.setDescription(
                "Standard RFC 9457 problem details response"
            );

            problemDetail.addProperty(
                "type",
                new StringSchema()
                    .format("uri")
                    .example("about:blank")
            );

            problemDetail.addProperty(
                "title",
                new StringSchema()
                    .example("Validation failed")
            );

            problemDetail.addProperty(
                "status",
                new IntegerSchema()
                    .format("int32")
                    .example(422)
            );

            problemDetail.addProperty(
                "detail",
                new StringSchema()
                    .example("One or more fields are invalid")
            );

            problemDetail.addProperty(
                "instance",
                new StringSchema()
                    .format("uri-reference")
                    .example("/api/v1/transactions")
            );

            ObjectSchema errors = new ObjectSchema();

            errors.setDescription(
                "Field-specific validation errors, present when applicable"
            );

            errors.setAdditionalProperties(
                new StringSchema()
            );

            problemDetail.addProperty("errors", errors);

            openApi.getComponents()
                .addSchemas("ProblemDetail", problemDetail);
        };
    }
}