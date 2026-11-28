package com.CV.PlantOps.Products.Config;

import com.CV.PlantOps.Products.Entity.Product;
import com.CV.PlantOps.Products.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductsDataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public void run(String... args) {

        if (productRepository.count() > 10) {
            return;
        }

        List<Product> products = List.of(

                // ==============================
                // CONSERVAS DE PESCADO
                // ==============================

                Product.builder()
                        .name("Conserva de atun en aceite vegetal")
                        .category("Enlatado")
                        .presentation("170 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(1095)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Conserva de atun en agua")
                        .category("Enlatado")
                        .presentation("170 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(1095)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Conserva de atun en aceite vegetal familiar")
                        .category("Enlatado")
                        .presentation("520 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(1095)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Sardinas en salsa de tomate")
                        .category("Enlatado")
                        .presentation("155 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(1095)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Caballa en aceite vegetal")
                        .category("Enlatado")
                        .presentation("425 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(1095)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Jurel en salsa de tomate")
                        .category("Enlatado")
                        .presentation("425 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(1095)
                        .active(true)
                        .build(),

                // ==============================
                // CONSERVAS VEGETALES
                // ==============================

                Product.builder()
                        .name("Duraznos en almibar")
                        .category("Enlatado")
                        .presentation("820 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Coctel de frutas en almibar")
                        .category("Enlatado")
                        .presentation("820 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Piña en rodajas")
                        .category("Enlatado")
                        .presentation("560 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Maiz dulce en conserva")
                        .category("Enlatado")
                        .presentation("300 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Arvejas en conserva")
                        .category("Enlatado")
                        .presentation("300 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Champinones en conserva")
                        .category("Enlatado")
                        .presentation("400 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                // ==============================
                // LEGUMBRES Y ALIMENTOS
                // ==============================

                Product.builder()
                        .name("Frejoles negros en conserva")
                        .category("Enlatado")
                        .presentation("400 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Garbanzos en conserva")
                        .category("Enlatado")
                        .presentation("400 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Lentejas en conserva")
                        .category("Enlatado")
                        .presentation("400 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Salsa de tomate")
                        .category("Enlatado")
                        .presentation("200 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(730)
                        .active(true)
                        .build(),

                // ==============================
                // BEBIDAS
                // ==============================

                Product.builder()
                        .name("Agua mineral sin gas")
                        .category("Bebida")
                        .presentation("500 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(365)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Agua mineral con gas")
                        .category("Bebida")
                        .presentation("500 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(365)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Jugo de durazno")
                        .category("Bebida")
                        .presentation("1 litro")
                        .measureUnit("mililitros")
                        .daysUsefulLife(270)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Jugo de naranja")
                        .category("Bebida")
                        .presentation("1 litro")
                        .measureUnit("mililitros")
                        .daysUsefulLife(270)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Nectar de mango")
                        .category("Bebida")
                        .presentation("500 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(270)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Bebida de maracuya")
                        .category("Bebida")
                        .presentation("500 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(270)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Limonada envasada")
                        .category("Bebida")
                        .presentation("1 litro")
                        .measureUnit("mililitros")
                        .daysUsefulLife(180)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Te helado de limon")
                        .category("Bebida")
                        .presentation("500 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(270)
                        .active(true)
                        .build(),

                // ==============================
                // BEBIDAS ENERGIZANTES Y OTROS
                // ==============================

                Product.builder()
                        .name("Bebida rehidratante de naranja")
                        .category("Bebida")
                        .presentation("500 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(365)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Bebida rehidratante de fresa")
                        .category("Bebida")
                        .presentation("500 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(365)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Bebida de manzana")
                        .category("Bebida")
                        .presentation("300 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(270)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Bebida de pera")
                        .category("Bebida")
                        .presentation("300 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(270)
                        .active(true)
                        .build(),

                // ==============================
                // PRODUCTOS ADICIONALES
                // ==============================

                Product.builder()
                        .name("Leche evaporada")
                        .category("Enlatado")
                        .presentation("400 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(365)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Crema de leche")
                        .category("Envasado")
                        .presentation("250 ml")
                        .measureUnit("mililitros")
                        .daysUsefulLife(180)
                        .active(true)
                        .build(),

                Product.builder()
                        .name("Pure de tomate")
                        .category("Envasado")
                        .presentation("500 gr")
                        .measureUnit("gramos")
                        .daysUsefulLife(365)
                        .active(true)
                        .build()
        );

        productRepository.saveAll(products);

    }
}

