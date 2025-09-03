package de.cgm.ecommerce;

import de.cgm.ecommerce.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({AppProperties.class})
public class CgmEcommerceMVP
{

    public static void main(String[] args) {
        SpringApplication.run(CgmEcommerceMVP.class, args);
    }

}
