package se.lexicon.e_commerce_platform.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Date and time when the order is placed
    @Column(nullable = false)
    private Instant orderDate;

    // Current status of the order
// Store enum as a readable string in the database
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CREATED;

    // Many orders can belong to one customer
// Every order must have a customer
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // One order contains many order items
    // Inverse side of the relationship
    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<OrderItem> items = new ArrayList<>();


    // Add an item and maintain both sides
    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }

        items.add(item);
        item.setOrder(this);
    }


    // Remove an order item and maintain both sides
    public void removeItem(OrderItem item) {

        // Check that the item is not null
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }

        // Prevent removing the last item from the order
        if (items.contains(item) && items.size() == 1) {
            throw new IllegalStateException(
                    "Order must contain at least one item");
        }

        // Remove the item and clear its relationship with Order
        if (items.remove(item)) {
            item.setOrder(null);
        }
    }
    // Executed before inserting a new order into the database
    @PrePersist
    void prePersist() {

        if (items == null || items.isEmpty()) {
            throw new IllegalStateException(
                    "Order must contain at least one item");
        }

        this.orderDate = Instant.now();
    }


}
