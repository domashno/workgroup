package se.lexicon.e_commerce_platform.entity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Product name
    @Column(nullable = false)
    private String name;

    // Product price
    @Column(nullable = false)
    private BigDecimal price;

    // Many products belong to one category
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // A product can have multiple image URLs
// Stores image URLs in a separate collection table
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "product_images",
            joinColumns = @JoinColumn(name = "product_id")
    )
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();


    // Many products can have many promotions
// Product is the owning side
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "products_promotions",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "promotion_id")
    )
    private Set<Promotion> promotions = new HashSet<>();

    // Add promotion and maintain both sides
    public void addPromotion(Promotion promotion) {

        if (promotion == null) {
            throw new IllegalArgumentException(
                    "Promotion cannot be null");
        }

        promotions.add(promotion);
        promotion.getProducts().add(this);
    }

    // Remove promotion and maintain both sides
    public void removePromotion(Promotion promotion) {

        if (promotion == null) {
            throw new IllegalArgumentException(
                    "Promotion cannot be null");
        }

        promotions.remove(promotion);
        promotion.getProducts().remove(this);
    }
}
