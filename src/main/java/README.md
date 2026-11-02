# Java Console Meal Planner

A Java-based console application designed to help users manage recipes, plan weekly meals, generate shopping lists, track grocery expenses, and create AI-powered meal plans.

The project demonstrates object-oriented programming, layered architecture, unit testing, file-based data persistence, and AI integration using Ollama.

## Features

### 1. Recipe Management
- Create, view, update, and delete recipes.
- Manage recipe ingredients and quantities.
- Prevent duplicate recipe names.
- Handle missing recipes with custom exceptions.

### 2. Weekly Meal Planning
- Assign recipes to specific dates and meal types.
- Organize meals into breakfast, lunch, and dinner.
- View meal plans within a selected date range.

### 3. Shopping List Generation
- Automatically generate shopping lists from planned meals.
- Combine ingredients shared across multiple recipes.
- Aggregate ingredient quantities.
- Group ingredients by name and measurement unit.

### 4. Grocery Expense Tracking
- Record grocery purchases and expenses.
- Calculate total grocery expenditure.
- Group expenses by week.
- Calculate average weekly spending.
- View expenditure history.

### 5. AI-Powered Meal Planning
- Generate meal plans using a locally running Ollama model.
- Build prompts using available recipes.
- Parse AI-generated JSON responses.
- Validate generated meal plans before saving.
- Convert AI responses into application meal-plan objects.

## Technologies

- **Java 21**
- **Maven**
- **JUnit 5** – Unit testing
- **Mockito** – Mocking dependencies
- **Ollama** – Local AI model integration
- **Jackson** – JSON processing
- **Jansi** – Console styling
- **CSV** – File-based data persistence
- **Git & GitHub** – Version control

## Project Architecture

The application follows a layered architecture to separate responsibilities and improve maintainability.


### Architectural Responsibilities
 Layer  Responsibility

Model : Defines application entities and domain objects.
Repository : Handles data access and persistence.
Service : Implements business logic and application rules.
Infrastructure : Handles external integrations, CSV operations, and AI communication.
UI Console : Handles user interaction and menu navigation.
Test : Contains unit tests for application logic.

## Getting Started

### Prerequisites

Make sure you have installed:

- JDK 21 or later
- Maven
- IntelliJ IDEA or another Java IDE
- Ollama (for AI meal planning)

### Installation

1. Clone the repository:

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

2. Navigate to the project directory:

```bash
cd Java_console_meal_planner
```

3. Build the project:

```bash
mvn clean install
```

4. Run the application from your IDE or Maven configuration.

## AI Integration with Ollama

The application uses Ollama to generate meal plans locally.

1. Install Ollama from [https://ollama.com/](https://ollama.com/).
2. Download the model:

```bash
ollama pull llama3.2
```

3. Start Ollama:

```bash
ollama serve
```

4. Configure the application to use the Ollama API endpoint:

```text
http://localhost:11434/api/chat
```

The AI meal planner uses the recipes already available in the application to generate meal suggestions. Generated responses are parsed and validated before being converted into meal-plan objects.

## Running Tests

Execute all unit tests using Maven:

```bash
mvn test
```

The project uses JUnit 5 and Mockito to test business logic and service dependencies.

## Future Improvements

- Replace CSV persistence with PostgreSQL.
- Introduce Spring Boot REST APIs.
- Implement user authentication and authorization.
- Add integration tests.
- Improve AI-generated meal recommendations.
- Support nutritional information and dietary preferences.