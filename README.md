# ⚽ Real Madrid Club Manager

A professional desktop application built with **JavaFX** and **Maven** to manage Real Madrid CF club operations, including members, staff, activities, and registrations.

## 🏗 Project Architecture

The project follows a **Clean MVC (Model-View-Controller)** architecture with a dedicated **Service** layer for business logic and a **DAO** (Data Access Object) layer for data management.

- **`com.example.view`**: UI components and layout logic.
- **`com.example.controller`**: Bridges the View and Service layers.
- **`com.example.service`**: Contains business rules (e.g., authentication logic).
- **`com.example.dao`**: Handles data persistence (mocked for now).
- **`com.example.model`**: POJOs representing the system entities.
- **`com.example.util`**: Shared helper classes (e.g., `LayoutHelper` for centering and scrolling).

## ✨ Features

- **Modern UI**: Gold & White theme inspired by Real Madrid CF.
- **Custom Design System**: Consistent styling via `main.css`.
- **Global Layout Helper**: Automatic centering and scroll support for all screens.
- **Role-based Login**: Dedicated flows for Admin and Member accounts.
- **Expanded Signup**: Detailed registration form for new members.

## 🚀 How to Run

### Prerequisites
- **JDK 21** or later.
- **Maven** installed.

### Commands
1. **Clone the project**
2. **Compile and Run**:
   ```bash
   mvn compile exec:java "-Dexec.mainClass=com.example.App"
   ```

## 🎨 Styling
All visual styles are managed in `src/main/resources/styles/main.css`. The application uses a custom design system for buttons, inputs, and cards.

---
*Created for ISAMM - POO Project.*
