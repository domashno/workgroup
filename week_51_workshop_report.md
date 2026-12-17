# Project Report: E-commerce Platform JPA (Part 1)

## 1. Project Overview

This project is the first part of building an **E-commerce platform** with a focus on **JPA (Java Persistence API)** and **One-to-One relationships** between core domain entities. The goal of Part 1 was to establish a solid foundation for the system by mapping the primary entities to database tables using Spring Data JPA.

The three core domain entities are:

- **Customer** – the primary user of the e-commerce system, holding first name, last name, a unique email, and a creation timestamp.
- **Address** – the customer's shipping/billing information (street, city, zip code).
- **UserProfile** – additional details about the customer such as nickname, phone number, and bio.

The application is built with **Spring Boot**, using the following key dependencies: Spring Data JPA, Spring Web, Spring Validation, Spring Boot DevTools, the H2 in-memory database (for testing), the MySQL Connector/J driver (for development/production), and Lombok.

Two important design discussions shaped the implementation:

1. **Database configuration (MySQL vs. H2).** The group discussed how to configure MySQL and H2 so that each member could run the application locally without conflicts. The databases were separated by profile/purpose — H2 as a lightweight database for testing and quick verification, and MySQL for the development/production data — so that each member's local environment would not interfere with the others.

2. **Relationship direction between Customer and UserProfile.** The class diagram (UML/Java view) suggested a bidirectional One-to-One relationship (with `UserProfile` mapping back to `Customer` via `mappedBy`), while the entity requirements also allowed a unidirectional approach. After discussion, the group **unanimously agreed to go unidirectional**, which keeps the model simpler: only the `Customer` entity holds the relationship references, avoiding the need to maintain inverse sides and reducing the risk of inconsistent object graphs.

---

## 2. Team Collaboration & Git Workflow

The group followed a collaborative workflow built around shared ownership of the codebase:

- **Division by entity:** The group agreed on a simple, clear rule — *whoever writes an entity/model file also writes that entity/model's repository file*. This meant each entity and its data-access layer were handled coherently by a single person, avoiding merge conflicts and keeping the mapping and query design consistent.
- **Merging:** Ervin was responsible for merging the finished code, ensuring the individual contributions were integrated into a single, working application.
- **Testing:** The group talked about running tests using the H2 database, but did not reach an agreement at the time everyone started working, since testing was not mentioned as part of the task requirements. In the end, **Ervin took the initiative and added the tests**, verifying the entities and repositories against the H2 database.

---

## 3. Team Roles & Responsibilities

| Member | Responsibilities |
|---|---|
| **Christopher** | Writing the project report. |
| **Ervin** | Created the project, organised the packages, configured the application properties, was responsible for merging the finished code, and added the tests. |
| **Ezhilarasi** | Implemented `UserProfile.java` and `UserProfileRepository.java`. |
| **Haleema** | Implemented `Customer.java` and `CustomerRepository.java`. |
| **Soraya** | Implemented `Address.java` and `AddressRepository.java`. |

---

## 4. Architecture & Implementation Summary

The application follows the standard layered **Spring Boot / MVC architecture**, with clear separation between the persistence layer (entities and repositories) and the web layer (controllers and services).

### Entities and Mapping

- **`Customer`** is the owner side of the relationships. It maps to the `customers` table with:
  - `id` as the primary key using an identity generation strategy,
  - `firstName` and `lastName` mandatory with a maximum length of 100,
  - `email` mandatory, unique, with a maximum length of 150,
  - `createdAt` set automatically when the customer is persisted,
  - a **unidirectional One-to-One** relationship to `Address`, with a mandatory `address_id` foreign key column.
- **`Address`** maps to the `addresses` table as a standalone entity — it does not reference `Customer` in the mapping, consistent with the decision to keep relationships unidirectional. Its `street`, `city`, and `zipCode` fields are mandatory (not nullable).
- **`UserProfile`** maps to the `user_profiles` table with `nickname` and `phoneNumber` mandatory (max length 100) and `bio` allowing up to 500 characters. Following the group's unanimous decision, the relationship between `Customer` and `UserProfile` is **unidirectional** rather than bidirectional.

### How the Layers Work Together (MVC Pattern)

- **Model (entities):** The JPA entity classes (`Customer`, `Address`, `UserProfile`) define the domain and are mapped by Hibernate to database tables. Because the relationships are unidirectional, all navigation from `Customer` to `Address`/`UserProfile` flows in one direction, keeping persistence behaviour predictable.
- **Persistence (repositories):** The Spring Data repository interfaces provide CRUD operations and derived queries without any boilerplate implementation; Spring generates the implementations at runtime.
- **Web layer:** Spring Web exposes the functionality through controllers, with validation (`spring-boot-starter-validation`) ensuring incoming data meets the entity constraints before it reaches the persistence layer.
- **Configuration:** The application properties (managed by Ervin) configure the datasource, JPA/Hibernate behaviour, and the environment-specific database (H2 for testing, MySQL for development), allowing every team member to run the application locally without conflicting with others.

---

## 5. Conclusion

Part 1 of the e-commerce platform successfully established the foundation of the system: three core entities mapped with Spring Data JPA, unidirectional One-to-One relationships, and repository interfaces with the required query methods. The group's key early decisions — separating the MySQL and H2 configurations to keep local environments conflict-free, unanimously choosing unidirectional relationships for simplicity, and pairing each entity with its repository under a single owner — kept the work parallelisable and the final merge clean.

Although testing was not part of the original task scope, Ervin went beyond the requirements by adding tests, verifying the entities and repositories against the H2 database. Building on this, the same entity–repository ownership model and testing approach can be reused for the upcoming parts of the project, such as orders, products, and more complex relationships.