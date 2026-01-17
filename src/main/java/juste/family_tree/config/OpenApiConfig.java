package juste.family_tree.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI familyTreeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Family Tree API")
                        .description("API REST pour la gestion d'arbres généalogiques avec Neo4j")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Family Tree Team")
                                .email("contact@familytree.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
