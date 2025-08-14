Here’s a **project prompt** for building an **Advanced Rail Ticket Booking System** using **Core Java and Java 8**:

---

## 🧾 Project Prompt: Advanced Rail Ticket Booking System (Core Java + Java 8)

### 🎯 Objective:

Develop a **console-based advanced rail ticket booking system** using **Core Java** and **Java 8 features** such as Streams, Lambda expressions, functional interfaces, and Optional. The system should allow users to **search trains**, **book/cancel tickets**, **check PNR status**, and **view train schedules** — with proper validations and data handling.

---

### 🧩 Functional Requirements:

1. **User Module**

   * Register and login (store users in-memory or via simple file-based storage).
   * View profile and booking history.

2. **Train Management**

   * List all trains (Train No, Name, Source, Destination, Departure Time, Arrival Time, Fare, Available Seats).
   * Search train by route (source → destination) or train number.

3. **Booking System**

   * Book a ticket by providing:

     * Train Number
     * Date of Journey
     * Passenger Details (Name, Age, Gender)
     * Number of seats
   * Display PNR, seat numbers, and booking summary.

4. **Ticket Cancellation**

   * Cancel ticket using PNR.
   * Update available seats accordingly.
   * Refund logic (e.g., partial refund if < 24 hrs left).

5. **PNR Status & Booking History**

   * Retrieve ticket details using PNR.
   * Display previous bookings for the logged-in user.

---

### 🛠 Technical Requirements:

* **Language:** Strictly Core Java (no Spring, no external frameworks).
* **Java Version:** Use Java 8 features wherever applicable.

  * **Streams & Filters** for listing/searching trains.
  * **Lambda Expressions** for sorting/filtering.
  * **Optional** for null-safe operations.
  * **Functional Interfaces** for ticket operations.
* **OOP Concepts:** Proper use of encapsulation, inheritance, polymorphism, and abstraction.
* **Data Storage:** Use in-memory collections (`ArrayList`, `HashMap`, etc.) or optional text file read/write (using `FileReader`, `BufferedWriter`).
* **Exception Handling:** Handle invalid inputs, train not found, seat unavailable, etc.
* **Thread Safety (Optional Advanced):** Use synchronization for booking/cancel logic in a multithreaded simulation.

---

### 📦 Suggested Classes:

* `User`, `Train`, `Passenger`, `Ticket`, `PNR`, `BookingSystem`, `TrainDatabase`, `AuthenticationService`, `MainApp`

---

### 🧠 Extra Features (Optional):

* Dynamic fare calculation based on distance and seat class.
* Add waitlisting and RAC logic.
* Generate ticket as a printable text file.
* Admin mode: Add/update/delete train routes.

---

Would you like a class diagram, code skeleton, or file structure to get started?
