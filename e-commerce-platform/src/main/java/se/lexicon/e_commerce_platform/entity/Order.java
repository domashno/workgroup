package se.lexicon.e_commerce_platform.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "order_date", nullable = false, updatable = false)
	private Instant orderDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private OrderStatus status;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@OneToMany(
			mappedBy = "order",
			cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE},
			orphanRemoval = true,
			fetch = FetchType.LAZY
	)
	@Builder.Default
	private List<OrderItem> items = new ArrayList<>();

	@PrePersist
	@PreUpdate
	private void validateAndPrepare() {
		if (this.orderDate == null) {
			this.orderDate = Instant.now();
		}
		if (this.items == null || this.items.isEmpty()) {
			throw new IllegalStateException("An Order must contain at least one OrderItem before being saved.");
		}
	}

	public void addItem(OrderItem item) {
		items.add(item);
		item.setOrder(this);
	}

	public void removeItem(OrderItem item) {
		items.remove(item);
		item.setOrder(null);
	}
}