# Product Management System

A beginner-friendly Java 17 / Spring Boot 3.5.7 Maven web application with Spring MVC,
Thymeleaf, JdbcTemplate and MySQL. The blue-and-white UI is responsive, with a shared
stylesheet, inventory statistics, name/ID search and a delete confirmation dialog.

## Login

- Username: `admin`
- Password: `admin123`
- Session expires after 15 minutes of inactivity.
- All product endpoints check the session. Logout invalidates it.

This is a local classroom/demo application, not production authentication.
The credentials are deliberately hardcoded. Do not deploy publicly with these
credentials. A production implementation needs Spring Security, hashed credentials,
CSRF tokens, HTTPS, access control, audit logging and additional testing.

## 1. Install prerequisites

- Java **JDK 17** (not only JRE)
- Eclipse IDE for Enterprise Java and Web Developers, or Spring Tools for Eclipse
- MySQL Server and MySQL Workbench (or the MySQL command line)
- Internet access for Eclipse/Maven to download dependencies on the first build

## 2. Extract and import

1. Extract the ZIP to a convenient folder.
2. Open Eclipse and choose a workspace.
3. Choose **File > Import > Maven > Existing Maven Projects**.
4. Browse to the extracted **ProductManagementSystem** folder (the folder containing pom.xml).
5. Select pom.xml, click Finish and wait for dependencies to resolve.
6. If imports are red, right-click the project > Maven > Update Project.
7. Check Window > Preferences > Java > Installed JREs and select your installed JDK 17.
   If required, set the project Java Build Path and Java Compiler to Java 17.

Do not create a new Spring Starter Project: this ZIP already contains the Maven project.

## 3. Prepare MySQL

1. Start your local MySQL Server and open Workbench.
2. Connect to your local MySQL instance.
3. Open and execute `database/setup.sql`. This creates productdb and the product table.
   It does not delete existing product records. The sample INSERT is optional.
4. Open `src/main/resources/application.properties`.
5. Configure the MySQL username and password.

The password is a placeholder, not your actual password. For a local lab you may
replace the following line (never commit real credentials to Git):

    spring.datasource.password=YOUR_ACTUAL_MYSQL_PASSWORD

Alternatively, keep the default file and set DB_USERNAME and DB_PASSWORD in
Run > Run Configurations > Java Application > Environment in Eclipse.
The default MySQL username is root and the default port is 3306. Change the JDBC URL
if your installation uses a different host or port.

## 4. Run the project

1. In src/main/java, open com.example.demo.ProductApplication.
2. Right-click > Run As > Spring Boot App (if installed), or Run As > Java Application.
3. Wait for the console to report the embedded Tomcat has started.
4. Open http://localhost:8080/ in your browser.
5. Log in with admin / admin123.

If Maven is installed in a terminal, you can alternatively run from the project root:

    mvn clean package
    mvn spring-boot:run

You do not need to install external Tomcat.

## 5. Try each operation

| Action | Result |
|---|---|
| Open localhost:8080 while logged out | Redirect to login |
| Enter wrong password | Error displayed |
| Enter admin / admin123 | Inventory dashboard opens |
| Add Product | Registration form opens |
| Save ID 101, Laptop, 45000, quantity 5 (or another unique ID) | Record inserted |
| View Products | Table displays MySQL records |
| Search Laptop or 101 | Matching records; dashboard totals still cover all products |
| Update | Pre-filled form; product ID cannot be edited through UI |
| Save Changes | Modified record displayed |
| Delete, then Cancel | Record stays |
| Delete, then Delete in confirmation | Record removed |
| Logout | Session invalidated and login page opens |
| Open /view without login | Redirect to login |
| Wait 15 minutes without requests | Next protected request redirects to login |

Check permanent storage with MySQL Workbench:

    USE productdb;
    SELECT * FROM product;

## 6. Project structure

    ProductManagementSystem/
    ├── pom.xml
    ├── database/setup.sql
    ├── README.md
    └── src/main/
        ├── java/com/example/demo/
        │   ├── ProductApplication.java
        │   ├── model/Product.java
        │   ├── dao/ProductDAO.java
        │   └── controller/
        │       ├── LoginController.java
        │       └── ProductController.java
        └── resources/
            ├── application.properties
            ├── static/css/style.css
            ├── static/js/products.js
            └── templates/
                ├── fragments.html
                ├── login.html
                ├── index.html
                ├── success.html
                ├── view.html
                └── update.html

## 7. Controller mappings

| Method | URL | Purpose |
|---|---|---|
| GET | /login | Login form |
| POST | /login | Login and create session |
| POST | /logout | Destroy session |
| GET | / | Register page |
| POST | /save | Insert into MySQL |
| GET | /success | Registration confirmation |
| GET | /view | List, search and statistics |
| GET | /edit?pid=101 | Fetch one record for editing |
| POST | /update | Update by product ID |
| POST | /delete | Delete by product ID |

## 8. Understand the flow

Browser -> Controller -> DAO -> JdbcTemplate -> MySQL

On a GET request, the controller places database records in a Model.
Thymeleaf renders the Model as HTML. On a POST request, the controller receives form
fields as a Product using @ModelAttribute and calls the matching DAO method.
The DAO uses parameterized SQL to read/write the MySQL table. The session stores
the authenticated username. The dashboard uses the product list for statistics and
in-memory filtering, not in-memory storage.

## 9. Troubleshooting

- Access denied for user: check MySQL username/password.
- Unknown database productdb: run database/setup.sql.
- Communications link failure: start MySQL and check port 3306.
- Port 8080 already in use: stop another app or change server.port (then use the new URL).
- Duplicate product ID: choose a unique positive ID.
- Red imports: verify JDK 17, internet access and Maven > Update Project.
- Whitelabel error page: check console for the actual exception, URL and database settings.

## Verification and limits

The source and archive were checked statically for files, mappings, dependencies,
template form fields and JavaScript syntax. Maven/JDK compiler and live MySQL were
not available in the build workspace, so compilation and end-to-end testing must
be performed in Eclipse using the steps above. The original learning schema's
DOUBLE price type is retained; use DECIMAL/BigDecimal for production currency.
