# E-commerce Platform (Spring Boot & JPA)

A Spring Boot JPA application implementing catalog management, order processing, ORM relationship mappings, repository query methods, N+1 query prevention, idempotent data seeding, and integration/persistence tests.

## Tech Stack

- **Language & Runtime**: Java (JDK 25 in IntelliJ IDEA; CLI Maven uses local environment JDK)
- **Framework**: Spring Boot, Spring Data JPA (Hibernate)
- **Database**: H2 in-memory database (`ddl-auto=update`)
- **Utilities & Testing**: Lombok, JUnit 5, AssertJ (`@DataJpaTest`, `TestEntityManager`)

## Project Structure

```text
src/main/java/se/lexicon/e_commerce_platform/
├── entity/
│   ├── Address.java
│   ├── Category.java
│   ├── Customer.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── OrderStatus.java
│   ├── Product.java
│   ├── Promotion.java
│   └── UserProfile.java
├── repository/
│   ├── AddressRepository.java
│   ├── CategoryRepository.java
│   ├── CustomerRepository.java
│   ├── OrderItemRepository.java
│   ├── OrderRepository.java
│   ├── ProductRepository.java
│   ├── PromotionRepository.java
│   └── UserProfileRepository.java
├── seeding/
│   └── DataSeeder.java
└── ECommercePlatformApplication.java

src/test/java/se/lexicon/e_commerce_platform/
├── ECommerceJpaPart1Test.java
└── ECommerceJpaPart2Test.java
```

## Key Features & Design Decisions

- **Customer & Profile/Address**: `Customer` connects to a required `Address` (`@OneToOne`, `CascadeType.PERSIST`, `CascadeType.REMOVE`) and an optional `UserProfile` (`@OneToOne`, `orphanRemoval = true`), with `@PrePersist` automatically populating `createdAt`.
- **Catalog & Categories**: `Product` owns the `@ManyToOne(fetch = FetchType.LAZY)` association to `Category` (`category_id`), while `Category` maintains the inverse `products` collection. Product image URLs are mapped as an `@ElementCollection` in `product_images`.
- **Promotions (`@ManyToMany`)**: `Product` is the owning side of `Product` ↔ `Promotion` via the `products_promotions` join table (`product_id`, `promotion_id`) with `FetchType.LAZY` and no `CascadeType.ALL`, preventing accidental deletion of shared promotions when a product is removed.
- **Orders & Line Items**: `Order` links to `Customer` (`customer_id`, `FetchType.LAZY`), stores `OrderStatus` (`CREATED`, `PAID`, `SHIPPED`, `CANCELLED`) as `@Enumerated(EnumType.STRING)`, and manages `OrderItem` entries via `@OneToMany(mappedBy = "order", cascade = {PERSIST, MERGE, REMOVE}, orphanRemoval = true)`.
- **Price Snapshot & Order Guard**: `OrderItem.priceAtPurchase` records the unit price at order time, and `Order`'s `@PrePersist`/`@PreUpdate` hook ensures `orderDate` is set and at least one `OrderItem` exists before persisting/updating (throwing `IllegalStateException`, wrapped by Spring Data JPA as `InvalidDataAccessApiUsageException`).
- **N+1 Query Avoidance**: `OrderRepository.findByStatus(OrderStatus)` uses `@EntityGraph(attributePaths = "items")` to load orders and their line items efficiently.
- **Idempotent Seeding**: `DataSeeder` (`CommandLineRunner`, `@Transactional`) checks for existing categories and products before inserting defaults (`Electronics`, `Books`, `Home & Kitchen` and sample products), making repeated application startups safe and idempotent.

## UML Class Diagram

```mermaid
classDiagram
    direction LR

    class Customer {
        -Long id
        -String firstName
        -String lastName
        -String email
        -Instant createdAt
        -Address address
        -UserProfile profile
    }

    class Address {
        -Long id
        -String street
        -String city
        -String postalCode
    }

    class UserProfile {
        -Long id
        -String nickname
        -String phoneNumber
        -String bio
    }

    class Category {
        -Long id
        -String name
        -List~Product~ products
    }

    class Product {
        -Long id
        -String name
        -List~String~ imageUrls
        -BigDecimal price
        -Category category
        -Set~Promotion~ promotions
    }

    class Promotion {
        -Long id
        -String code
        -LocalDate startDate
        -LocalDate endDate
        -Set~Product~ products
    }

    class Order {
        -Long id
        -Instant orderDate
        -OrderStatus status
        -Customer customer
        -List~OrderItem~ items
    }

    class OrderItem {
        -Long id
        -Integer quantity
        -BigDecimal priceAtPurchase
        -Order order
        -Product product
    }

    class OrderStatus {
        <<enumeration>>
        CREATED
        PAID
        SHIPPED
        CANCELLED
    }

    Customer "1" --> "1" Address : address_id
    Customer "1" --> "0..1" UserProfile : profile_id
    Category "1" --> "0..*" Product : products
    Product "0..*" --> "1" Category : category_id
    Product "0..*" -- "0..*" Promotion : products_promotions
    Customer "1" --> "0..*" Order : customer_id
    Order "1" --> "1..*" OrderItem : items
    Order "0..*" --> "1" OrderStatus : status
    OrderItem "0..*" --> "1" Product : product_id
```

## Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    ADDRESSES {
        BIGINT id PK
        VARCHAR street
        VARCHAR city
        VARCHAR postal_code
    }

    USER_PROFILES {
        BIGINT id PK
        VARCHAR nickname
        VARCHAR phone_number
        VARCHAR bio
    }

    CUSTOMERS {
        BIGINT id PK
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR email UK
        TIMESTAMP created_at
        BIGINT address_id FK
        BIGINT profile_id FK
    }

    CATEGORIES {
        BIGINT id PK
        VARCHAR name UK
    }

    PRODUCTS {
        BIGINT id PK
        VARCHAR name
        DECIMAL price
        BIGINT category_id FK
    }

    PRODUCT_IMAGES {
        BIGINT product_id FK
        VARCHAR image_url
    }

    PROMOTIONS {
        BIGINT id PK
        VARCHAR code UK
        DATE start_date
        DATE end_date
    }

    PRODUCTS_PROMOTIONS {
        BIGINT product_id FK
        BIGINT promotion_id FK
    }

    ORDERS {
        BIGINT id PK
        TIMESTAMP order_date
        VARCHAR status
        BIGINT customer_id FK
    }

    ORDER_ITEMS {
        BIGINT id PK
        INT quantity
        DECIMAL price_at_purchase
        BIGINT order_id FK
        BIGINT product_id FK
    }

    ADDRESSES ||--|| CUSTOMERS : address_id
    USER_PROFILES ||--o| CUSTOMERS : profile_id
    CATEGORIES ||--o{ PRODUCTS : category_id
    PRODUCTS ||--o{ PRODUCT_IMAGES : product_id
    PRODUCTS ||--o{ PRODUCTS_PROMOTIONS : product_id
    PROMOTIONS ||--o{ PRODUCTS_PROMOTIONS : promotion_id
    CUSTOMERS ||--o{ ORDERS : customer_id
    ORDERS ||--o{ ORDER_ITEMS : order_id
    PRODUCTS ||--o{ ORDER_ITEMS : product_id
```

## Repository Overview

| Repository | Notable Query Methods |
| :--- | :--- |
| `CategoryRepository` | `findByNameIgnoreCase`, `existsByName`, `findByNameContainingIgnoreCase` |
| `ProductRepository` | `findByCategory_NameIgnoreCase`, `findByPriceBetween`, `findByNameContainingIgnoreCase`, `findByPriceLessThan`, `findAllByOrderByPriceAsc`, `findAllByOrderByPriceDesc`, `countByCategory_Id`, `findByCategory_Id` |
| `OrderRepository` | `findByCustomer_Id`, `findByStatus` (`@EntityGraph(attributePaths = "items")`), `findByOrderDateAfter`, `findByOrderDateBetween`, `findOrdersContainingProduct`, `countByStatus`, `findByCustomer_IdAndStatus` |
| `OrderItemRepository` | `findByOrder_Id`, `findByProduct_Id`, `findByQuantityGreaterThan` |
| `PromotionRepository` | `findActiveOnDate`, `findByCodeIgnoreCase`, `findByStartDateAfter`, `findByEndDateBefore`, `findByEndDateIsNull`, `findActiveToday` |

## Running Tests & Application

- **IntelliJ IDEA**: Run `ECommercePlatformApplication` to initialize H2 and execute `DataSeeder`, or run `ECommerceJpaPart1Test` and `ECommerceJpaPart2Test` to verify persistence, queries, cascading, orphan removal, business rules, and `@EntityGraph` loading.
- **Maven CLI**: Run `mvn clean test` using a `JAVA_HOME` matching the project's compile JDK version.

## Git History (`feature/jpa-part2`)

- `44267e6` — `feat: add catalog and order entities with OrderStatus enum`
- `4ebb5cb` — `feat: add Part 2 repositories with EntityGraph for N+1 prevention`
- `a18f4f9` — `feat: add idempotent DataSeeder for initial catalog data`
- `042036d` — `test: add Part 2 JPA persistence and query tests`
