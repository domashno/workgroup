package se.lexicon.e_commerce_platform.config;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import se.lexicon.e_commerce_platform.entity.Category;
import se.lexicon.e_commerce_platform.entity.Product;
import se.lexicon.e_commerce_platform.repository.CategoryRepository;
import se.lexicon.e_commerce_platform.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner{

    private final CategoryRepository categoryRepository;

    private final ProductRepository productRepository;

    // Automatically executed when the application starts
    @Override
    public void run(String... args) throws Exception {
        List<String> names = List.of(
                "Electronics",
                "Books",
                "Clothing"
        );

        for (String name : names) {

            // Check whether the category already exists
            if (categoryRepository.findByNameIgnoreCase(name).isEmpty()) {
                Category category = new Category();
                category.setName(name);

                categoryRepository.save(category);
            }

        }

        seedProduct("Laptop", "8000", "Electronics");
        seedProduct("Phone", "5000", "Electronics");
        seedProduct("Java Programming", "350", "Books");
        seedProduct("Jacket", "700", "Clothing");



    }

    private void seedProduct(String name, String price,
                             String categoryName) {

        // Find an existing category
        Category category = categoryRepository
                .findByNameIgnoreCase(categoryName)
                .orElseThrow();

        // Insert product only if it does not already exist
        if (!productRepository.existsByNameIgnoreCaseAndCategory_Id(
                name, category.getId())) {

            Product product = new Product();

            product.setName(name);
            product.setPrice(new BigDecimal(price));
            //Products linked to categories
            product.setCategory(category);

            productRepository.save(product);
        }
    }
}
