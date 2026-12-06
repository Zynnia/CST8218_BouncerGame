# CST8218 Assignment 2 – Bouncer Game

A Jakarta EE web application that simulates bouncers: square objects that fall under gravity, bounce off the floor and ceiling, and slow down until they come to rest. It builds on our Assignment 1 solution.

Assignment 2 adds:

- user accounts and Basic authentication
- access by security group
- a user administration area
- French localization
- automated tests
- a React page

**Group 14:** Brian Huynh and Mohammadreza Amiri

## Features

| Feature | Where |
|---|---|
| Bouncer CRUD JSF pages | `src/main/webapp/bouncer/` |
| Simulation (updates every bouncer once per second) | `ejb/BouncerGame.java` |
| RESTful API for bouncers | `service/BouncerFacadeREST.java` |
| User administration area (merged from Lab 4) | `src/main/webapp/appuser/`, `AppUserController.java` |
| Hashed and salted passwords (PBKDF2) | `entity/AppUser.java` |
| Basic authentication against the APPUSER table | `JakartaRestConfiguration.java` |
| Access rules for each group | `WEB-INF/web.xml`, `WEB-INF/glassfish-web.xml` |
| Language selector and French translation | `index.xhtml`, `LocaleBean.java`, `Bundle_fr.properties` |
| React page: table, animated canvas, edit form | `src/main/webapp/ReactCanvas.html` |
| JUnit 5 tests | `src/test/java/.../entity/BouncerTest.java` |
| Selenium IDE tests | `src/test/selenium/BouncerGame.side` |

Java paths are under `CST8218-bouncergame2/src/main/java/cst8218/huyn0126/bouncergame/brian/`.

## Who can use what

| Group | Bouncer JSF pages (`/faces/bouncer/*`) | RESTful API (`/resources/*`) | User admin (`/faces/appuser/*`) | Index page |
|---|---|---|---|---|
| AdmGroup | Yes | Yes | Yes | Yes |
| JSFGroup | Yes | No (403) | No (403) | Yes |
| APIGroup | No (403) | Yes | No (403) | Yes |
| Any other user, or not logged in | No | No | No | Yes |

The React page itself can be opened by anyone. Its data comes from the RESTful API, though, so it only shows bouncers to APIGroup and AdmGroup users.

## Requirements

- JDK 21
- NetBeans 21, which includes Maven
- GlassFish 7 (Jakarta EE 10)
- MySQL 8 with a database named `mydatabase`

## Setup

1. Clone the repository and open the `CST8218-bouncergame2` folder in NetBeans as a project.
2. Start MySQL. The connection pool and the `java:app/bouncerGameDB` data source are defined in `WEB-INF/glassfish-resources.xml`. Change the user name and password there to match your MySQL account.
3. Run the project on GlassFish. JPA creates the `BOUNCER` and `APPUSER` tables the first time the application is deployed.
4. On the first start, `AppUserSeeder` creates an administrator account `admin` / `admin` in AdmGroup, but only if no AdmGroup account exists yet. Log in with it and change the password.
5. Open **User Administration** from the index page and create test accounts, one in each group (for example `JSF` in JSFGroup and `API` in APIGroup).

## URLs

The context root is `http://localhost:8080/CST8218-bouncergame2`.

| Page | Path |
|---|---|
| Index page (language selector and links) | `/` or `/faces/index.xhtml` |
| Bouncer list | `/faces/bouncer/List.xhtml` |
| User administration | `/faces/appuser/List.xhtml` |
| React page | `/ReactCanvas.html` |
| RESTful API | `/resources/cst8218.huyn0126.bouncergame.brian.entity.bouncer` |

### RESTful API

All of these endpoints need Basic authentication as an APIGroup or AdmGroup user.

| Method | Path (after the API base) | Result |
|---|---|---|
| GET | `/bouncers` | All bouncers |
| GET | `/bouncers/{id}` | One bouncer |
| GET | `/count` | Number of bouncers |
| GET | `/{from}/{to}` | A range of bouncers |
| POST | `/` | Creates a bouncer |
| PUT | `/{id}` | Replaces a bouncer |
| PATCH | `/{id}` | Updates only the fields that are sent |
| DELETE | `/{id}` | Deletes a bouncer |
| PUT | `/bouncers` | 405 Method Not Allowed |

## Testing

- **JUnit 5:** checks the movement rules (gravity, maximum speed, bounces, coming to rest) and the validation limits of the Bouncer entity. Run them with **Test** in NetBeans or with `mvn test`.
- **Selenium IDE:** open `src/test/selenium/BouncerGame.side` in Selenium IDE and run the **BouncerGame JSF Pages** suite.
  - The tests create, view, edit and delete bouncers, check the required-field messages and the French Create page, and check that a JSFGroup user gets 403 on the user administration pages.
  - They log in as user `JSF` with password `JSF`, so create that account in JSFGroup first.
- **Postman:** tests that the RESTful API succeeds and fails as expected for each group, covering both authentication and authorization.

## Collaboration

We use a private GitHub repository with one branch per feature, for example `feature/ReactCanvas` or `fix/IndexPageAccess`. Changes are merged into `main` only through pull requests.

GitHub does not allow branch protection on private repositories with a free account, so we keep this rule ourselves: nobody pushes directly to `main`.
