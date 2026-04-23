# Bookstore
- Allows creation, updation and deletion of books 
 
## How To Run Using Maven
- At the folder where the pom.xml is found, at the console, please type this below at the command line and enter
  -  mvn spring-boot:run

## Details About The Application Implementation
- Authorization, and Authentication:  used Basic Authentication, user/password stored in the database, and the roles manually added to each user (user, admin).
- Only admin is allowed to delete
- Database: h2 in memory, and managed by liquibase
- Api:  Open Api generates the java interface and models
- Testing:  Integration test is done in BookstoreApplicationTests.java
- Manual Test:  Run http/bookstore-api.http, using dev environment 