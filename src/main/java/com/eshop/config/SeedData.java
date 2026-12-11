package com.eshop.config;

import com.eshop.entity.Product;
import com.eshop.entity.Role;
import com.eshop.entity.User;
import com.eshop.repository.ProductRepository;
import com.eshop.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Jeu de donnees de demo : comptes de test + catalogue initial.
 * Execute au demarrage uniquement si la base est vide.
 */
@Configuration
public class SeedData {

    @Bean
    public CommandLineRunner seed(UserRepository userRepository,
                                  ProductRepository productRepository,
                                  PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(User.builder()
                        .email("admin@eshop.com")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("Admin E-Shop")
                        .role(Role.ADMIN)
                        .build());

                userRepository.save(User.builder()
                        .email("client@eshop.com")
                        .password(passwordEncoder.encode("client123"))
                        .fullName("Client Demo")
                        .role(Role.CLIENT)
                        .build());
            }

            if (productRepository.count() == 0) {
                productRepository.saveAll(List.of(
                        product("Ordinateur portable ProBook 15",
                                "Ordinateur portable 15,6 pouces, 16 Go RAM, SSD 512 Go",
                                "8990.00", 12),
                        product("Ecran LED 27 pouces",
                                "Ecran Full HD 27 pouces, dalle IPS, connectique HDMI",
                                "2490.00", 20),
                        product("Clavier mecanique RGB",
                                "Clavier mecanique switches rouges, retroeclairage RGB",
                                "890.00", 35),
                        product("Souris sans fil ergonomique",
                                "Souris sans fil 1600 DPI, autonomie 12 mois",
                                "349.00", 50),
                        product("Casque audio Bluetooth",
                                "Casque sans fil avec reduction de bruit, 30h d'autonomie",
                                "649.00", 25),
                        product("Webcam Full HD",
                                "Webcam 1080p avec micro integre et cache confidentialite",
                                "549.00", 18),
                        product("Disque dur externe 1 To",
                                "Disque dur portable 1 To, USB 3.0",
                                "749.00", 30),
                        product("Sac a dos pour ordinateur",
                                "Sac a dos 15 pouces, compartiment antivol, resistant a l'eau",
                                "399.00", 40),
                        product("Hub USB-C 7 en 1",
                                "Hub USB-C : HDMI 4K, 3 ports USB, lecteur SD, PD 100W",
                                "449.00", 28),
                        product("Support ordinateur portable",
                                "Support aluminium reglable, ventilation passive",
                                "279.00", 22)));
            }

            System.out.println("""
                    ================================================
                     E-Shop demarre !
                     Comptes de demo :
                       - admin@eshop.com  / admin123  (ADMIN)
                       - client@eshop.com / client123 (CLIENT)
                     Swagger UI : http://localhost:8080/swagger-ui.html
                    ================================================""");
        };
    }

    private Product product(String name, String description, String price, int stock) {
        return Product.builder()
                .name(name)
                .description(description)
                .price(new BigDecimal(price))
                .stock(stock)
                .build();
    }
}
