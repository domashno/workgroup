package se.lexicon.e_commerce_platform.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "promotions")
public class Promotion {

    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique promotion code
    @Column(unique = true, nullable = false)
    private String code;

    // Promotion starting date
    @Column(nullable = false)
    private LocalDate startDate;

    // Promotion ending date (can be null)
    private LocalDate endDate;


    // One promotion can apply to many products
// Promotion is the inverse side
    @ManyToMany(mappedBy = "promotions", fetch = FetchType.LAZY)
    private Set<Product> products = new HashSet<>();
}
