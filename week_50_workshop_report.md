# Project Report: Shipping Cost Calculator — Spring Framework Refactoring

## 1. Project Overview

The application is a shipping cost calculator that receives a shipping request containing a destination (**DOMESTIC** or **INTERNATIONAL**), a shipping speed (**STANDARD** or **EXPRESS**), and a package weight in kilograms. Based on this information, the application selects the correct shipping strategy and calculates the final shipping cost.

The original version of the application was written in pure Java: all objects were created manually with the `new` keyword and dependencies were wired together inside the main method. The main task of the project was to refactor this application using the Spring Framework so that:

- Object creation is handled by the **Spring IoC Container**
- Dependencies are injected using **Spring Dependency Injection (DI)**
- The application logic remains the same, but Spring manages the object graph

The refactoring involved configuring the Spring container, registering the application classes as Spring beans, using constructor-based dependency injection, and transferring all manual object creation to the IoC container.

---

## 2. Team Collaboration & Git Workflow

When the group reviewed the task, it became clear that there was not much work to divide among the five members. For that reason, the group decided that **every group member should complete the task on their own**. Each member independently implemented the refactoring, which allowed everyone to practice the full workflow personally: setting up the project, configuring the Spring container, and verifying that the application still behaved correctly.

Working independently also made the Git workflow straightforward, with each member maintaining their own copy of the project and committing their own version of the refactored solution.

Beyond the code itself, the group used its discussions to reflect on two important topics:

1. **Spring configuration styles** — the group discussed why we use the Java annotation configuration style versus the java bean annotation configuration style, and the trade-offs between them.
2. **The effect of artificial intelligence on programmers** — this discussion produced two complementary viewpoints (see Section 5).

---

## 3. Team Roles & Responsibilities

Because the workload was small, the group agreed that roles would not be split by task but shared equally:

| Group Member | Role / Responsibility |
|---|---|
| Christopher | Completed the refactoring independently; contributed to the discussion on AI and learning |
| Ervin | Completed the refactoring independently; contributed to the discussion on AI AI and learning |
| Ezhilarasi | Completed the refactoring independently; contributed to the discussion on AI and learning |
| Haleema | Completed the refactoring independently ; contributed to the discussion on AI and learning|
| Soraya | Completed the refactoring independently; contributed to the discussion on AI and learning |


Each member was responsible for producing a complete, working version of the refactored application, ensuring that everyone gained hands-on experience with the Spring IoC container and dependency injection.

---

## 4. Architecture & Implementation Summary

The application is designed using interfaces and multiple implementations rather than a single monolithic class.

The design consists of a common interface, **`ShippingCostCalculator`**, with multiple implementations, each responsible for a specific case:

- **Standard Domestic Shipping** — knows which type of request it supports and how to calculate the cost for that request
- **Express International Shipping** — knows which type of request it supports and how to calculate the cost for that request

Two supporting components coordinate the calculation process:

- A **factory** that selects the correct `ShippingCostCalculator` based on the request
- A **service** that uses the factory to calculate and return the shipping cost
- A **main entry point** that previously created objects and wired dependencies together manually

### How the Layers Work Together (Strategy Pattern & Spring IoC)

The design separates *what* the application does (the shipping rules) from *how* the objects are assembled (the wiring). In the original version, the main method created every object with `new` and passed dependencies by hand. After refactoring, the flow works as follows:

1. The Spring container is configured and started at application launch.
2. The shipping strategy classes are registered as Spring beans, so the IoC container — not the application code — is responsible for creating them.
3. Dependencies between the factory, the service, and the strategies are provided through **constructor-based dependency injection**, which makes the dependencies explicit and the objects easier to test.
4. The main entry point is reduced to retrieving the wired object graph from the container and running the application.

This design allows the application to support multiple shipping rules, be extended easily without rewriting existing logic, and keep object creation fully under the control of the Spring container.

---

## 5. Conclusion

The project successfully demonstrated the core benefits of the Spring Framework: replacing manual object creation and wiring with an IoC container, constructor-based dependency injection, and cleanly separated shipping strategies.

The group also gained two valuable perspectives on the role of **artificial intelligence** in software development. One member argued that AI is best used as a **teacher** — a tool that helps you understand concepts in depth and ultimately makes someone better at software. Another member warned that AI can cause **"brain rot"** depending on how it is used, if it replaces thinking rather than supporting it.

Overall, all members of the group left the exercise a little worried about the future of software developers. The shared conclusion was that the value of a developer lies not in writing boilerplate by hand, but in understanding the underlying design deeply enough to guide and verify the tools — including AI — that are used to build software.