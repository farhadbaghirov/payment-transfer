package org.fintech.transfer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {


    @Bean
    public OpenAPI myOpenAPI() {
        Contact contact = new Contact();
        contact.setEmail("ferhadbagirov@@gmail.com");
        contact.setName("Farhad Baghirov");
        Info info = new Info()
                .title("Payment Transfer")
                .version("1.0")
                .contact(contact)
                .description("This API exposes endpoints to make transfer and view accounts and their transactions.");

        return new OpenAPI().info(info);
    }
}
