# E-commerce Platform (Spring Boot & JPA)

A Spring Boot JPA workshop project implementing the core domain model, ORM relationships, repository query layer, N+1 prevention, and idempotent data seeding for an e-commerce platform.

## Tech Stack

- **Java** (JDK 25 in IntelliJ; see note below regarding Maven CLI)
- **Spring Boot** & **Spring Data JPA** (Hibernate)
- **H2 Database** (in-memory, configured with `ddl-auto=update`)
- **Lombok**
- **JUnit 5** & **AssertJ** (`@DataJpaTest`, `TestEntityManager`)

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
