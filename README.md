# Shop Management System Server

## Project Description
The **Shop Management System Server** is a Java-based backend application designed for a distributed shop management environment. It facilitates user authentication, product management, sales processing, and customer tracking using a combination of RMI (Remote Method Invocation) for communication, Hibernate for ORM (Object-Relational Mapping), and ActiveMQ for asynchronous messaging (OTP delivery).

### Key Features
- **User Authentication & Security**: Implements a 2FA (Two-Factor Authentication) system using OTP (One-Time Password).
- **Distributed Communication**: Uses Java RMI to expose services to remote clients on port 3000.
- **Data Persistence**: Utilizes Hibernate 4.3.1 with MySQL for managing entities such as Products, Users, Sales, and Customers.
- **Asynchronous OTP Service**: Leverages Apache ActiveMQ to queue OTP messages, which are then consumed by a dedicated `EmailConsumer` to send real emails via SMTP (Gmail).
- **Sales Processing**: Handles complex sales operations, including tracking sale items and customer details.

## Technologies Used
- **Java**: Primary programming language.
- **RMI**: For distributed object communication.
- **Hibernate**: For database mapping and operations.
- **MySQL**: The underlying relational database.
- **ActiveMQ**: Message broker for handling OTP delivery.
- **JavaMail**: For sending emails to users.
- **Ant**: Build tool for compilation and packaging.

## Project Structure
- `src/com/shop/server`: Contains the main entry point (`ServerMain.java`).
- `src/com/shop/rmi/api`: Defines the remote service interface (`ShopService.java`).
- `src/com/shop/dao`: Implements the service logic (`ShopServiceImplementation.java`).
- `src/com/shop/model`: Contains Hibernate-mapped entity classes (User, Product, Sale, etc.).
- `src/com/shop/util`: Utility classes for Hibernate configuration, ActiveMQ messaging, and OTP processing.
- `lib`: External dependencies (Hibernate, ActiveMQ, MySQL Connector, etc.). Tracked in the repository for portability.

## How It Is Built
The project is configured as a NetBeans Java project and uses **Apache Ant** for the build process.

### Prerequisites
- JDK 8 or higher.
- MySQL Server (with a database named `shop_sales_distributed_db`).
- Apache ActiveMQ (running and accessible at the default broker URL).
- Apache Ant.

### Build Steps
1. **Database Configuration**:
   Update `src/hibernate.cfg.xml` with your MySQL credentials (replace `YOUR_DB_USERNAME` and `YOUR_DB_PASSWORD`).
2. **Email Configuration**:
   Update `src/com/shop/util/EmailConsumer.java` with your SMTP credentials (replace `YOUR_EMAIL@gmail.com` and `YOUR_APP_PASSWORD`).
3. **Compilation & Packaging**:
   Run the following command in the project root:
   ```bash
   ant jar
   ```
   This will compile the source code and generate the executable JAR file in the `dist/` directory.
4. **Running the Server**:
   Ensure ActiveMQ is running, then execute:
   ```bash
   java -jar dist/ShopMgtSystemServer26858.jar
   ```
   The server will start on port 3000 and wait for RMI client connections.
