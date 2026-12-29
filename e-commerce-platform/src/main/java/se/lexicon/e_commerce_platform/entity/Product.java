package se.lexicon.e_commerce_platform.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String name;

	@ElementCollection(fetch = FetchType.LAZY)
	@CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
	@Column(name = "image_url", nullable = false)
	@Builder.Default
	private List<String> imageUrls = new ArrayList<>();

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "products_promotions",
			joinColumns = @JoinColumn(name = "product_id"),
			inverseJoinColumns = @JoinColumn(name = "promotion_id")
	)
	@Builder.Default
	private Set<Promotion> promotions = new HashSet<>();

	public void addPromotion(Promotion promotion) {
		this.promotions.add(promotion);
		promotion.getProducts().add(this);
	}

	public void removePromotion(Promotion promotion) {
		this.promotions.remove(promotion);
		promotion.getProducts().remove(this);
	}
}