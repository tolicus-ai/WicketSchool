# Wicket School

A hands-on tutorial for **Apache Wicket 10**, written as a working web application. Every page
explains one Wicket topic, shows a live demo, and displays its own Java, HTML and properties
source code.

| Technology | Version | Used for |
|---|---|---|
| Java | 17 | language level (`maven.compiler.release=17`) |
| Apache Wicket | 10.12 | pages, components, forms, AJAX, authentication, authorization |
| Spring Framework | 6.2 | dependency injection (`@SpringBean`) and transactions |
| Hibernate ORM | 6.6 | JPA provider, with the community `SQLiteDialect` |
| SQLite | 3.55 (sqlite-jdbc) | the database: one file, no server |
| Bootstrap / Bootstrap Icons | 5.3 / 1.13 | look and feel, delivered as WebJars |
| JUnit 5, WicketTester, Spring TestContext, AssertJ | | tests |

## Running the site

Only a JDK 17 or newer is needed. The Maven Wrapper downloads Maven itself.

```bash
# Windows
mvnw.cmd jetty:run
# Linux / macOS
./mvnw jetty:run
```

Then open <http://localhost:8080/>. The first start creates `data/wicket-school.db` (SQLite) and
`data/uploads/`, plus two demo accounts:

| Username | Password | Roles |
|---|---|---|
| `admin` | `admin123` | USER, ADMIN |
| `student` | `student123` | USER |

`jetty:run` starts Wicket in DEVELOPMENT mode (detailed error pages, markup reloading). To build
a deployable WAR (Jetty 12 / Tomcat 10.1 or newer, Servlet 6) run `mvnw package`. The WAR is
written to `target/wicket-school.war` and runs in DEPLOYMENT mode.

## Running the tests

```bash
mvnw test
```

The suite has 200+ tests in two groups:

* **Service tests** (`com.wicketschool.service`, `repository`): JUnit 5 with Spring's TestContext
  against a real SQLite file in `target/test-data`. Each test is `@Transactional` and rolled back.
* **Page tests** (`com.wicketschool.web..`): `WicketTester` and `FormTester` render every page,
  click links, submit forms (including file uploads), fire AJAX events, and check authorization.
  `AllPagesTest` also serializes every page, which catches entities or beans stored in pages by mistake.

All tests share one Spring context, configured by the `@SchoolSpringTest` annotation.

## The lessons

| # | Lesson | Topics |
|---|---|---|
| 1 | Components & Models | component tree, `Label`, `Link`, `Model`, lambda models, `PropertyModel`, `CompoundPropertyModel`, escaping |
| 2 | Pages & Navigation | bookmarkable pages, `PageParameters`, mounting, `setResponsePage`, stateful navigation |
| 3 | Layouts & Reusable Markup | markup inheritance, `Panel`, `Fragment`, `Border`, `<wicket:enclosure>` |
| 4 | Repeaters & Data Tables | `RepeatingView`, `ListView`, `DataView` + `IDataProvider`, AJAX paging, sortable `DataTable` |
| 5 | Forms & Validation | all common form components, converters, built-in/custom/lambda/form validators, Bootstrap feedback |
| 6 | AJAX & Dynamic Content | `AjaxLink`, live search, dependent selects, timers, show/hide, `AjaxButton`, `ModalDialog`, `AjaxLazyLoadPanel` |
| 7 | Authentication | `AuthenticatedWebApplication`/`Session`, sign in/out, registration, PBKDF2 passwords, session fixation |
| 8 | Authorization | `@AuthorizeInstantiation`, `@AuthorizeAction`, `MetaDataRoleAuthorizationStrategy`, defense in depth |
| 9 | File Upload & Download *(members only)* | multipart forms, size limits, safe storage, `DownloadLink`, AJAX delete with confirmation |
| 10 | Dependency Injection & Persistence | Spring wiring, `@SpringBean` proxies, JPA entities and repositories, `LoadableDetachableModel` |
| 11 | Localization | `.properties` / `.utf8.properties`, `<wicket:message>`, `StringResourceModel`, plurals, locale-aware formats |
| 12 | Testing | `WicketTester`, `FormTester`, AJAX and security tests, serialization checks |

There are also private pages: the member dashboard (`/member`, profile and password forms) and the
admin page (`/admin`, statistics, user role management, contact messages). Error pages for 403,
404, 410 and 500 send the right HTTP status.

## Project structure

```
src/main/java/com/wicketschool
├── WicketApplication.java        Wicket entry point: security, CSP, CSRF, error pages, URL mounting
├── config/                       Spring configuration (AppConfig, PersistenceConfig: SQLite + Hibernate)
├── domain/                       JPA entities (User, UploadedFile, ContactMessage, GlossaryEntry, ...)
├── repository/                   EntityManager-based queries, safe sorting (Sort)
├── service/                      @Transactional services, password hashing, demo data
└── web/
    ├── base/                     BasePage layout, navbar, Bootstrap helpers, SourceCodePanel, EntityModel
    ├── lessons/                  Lesson registry, LessonPage base class and one package per lesson
    ├── auth/                     LoginPage, RegisterPage, LogoutPage
    ├── member/, admin/           private pages
    └── error/                    error pages
src/main/webapp/WEB-INF/web.xml   Spring ContextLoaderListener + WicketFilter
src/main/resources/               application.properties, logback.xml, webjars.properties (filtered)
```

Following Wicket's convention, each component's `.html` and `.properties` files sit next to its
`.java` file in `src/main/java`. The POM copies them onto the classpath, together with the `.java`
files themselves, so the lessons can show their source code. Wicket never serves `.java` or
`.properties` files to browsers.

## Configuration

`src/main/resources/application.properties` holds every setting. Each can be overridden with a
system property:

```bash
mvnw jetty:run -Dschool.db.file=C:/temp/school.db -Dschool.upload.max-size-kb=10240
```

| Property | Default | Meaning |
|---|---|---|
| `school.db.file` | `data/wicket-school.db` | SQLite database file |
| `school.db.schema` | `update` | Hibernate `hbm2ddl.auto` |
| `school.db.show-sql` | `false` | log SQL statements |
| `school.upload.dir` | `data/uploads` | where uploaded files are stored |
| `school.upload.max-size-kb` | `5120` | maximum upload size |
| `school.security.pbkdf2.iterations` | `600000` | password hashing work factor |
| `school.demo-data.enabled` | `true` | create demo accounts and the glossary on first start |

To start from scratch, stop the server and delete the `data/` folder.

## Security features worth a look

* A strict Content-Security-Policy (Wicket's default, with nonces). The site has no inline scripts
  or styles, and only `data:` images are allowed in addition, for Bootstrap's icons.
* CSRF protection through `ResourceIsolationRequestCycleListener` (Fetch Metadata and Origin checks).
* PBKDF2-HMAC-SHA256 password hashes, constant-time comparison, and the same response time for
  unknown users and wrong passwords.
* The session id is replaced on sign-in; logout invalidates the session.
* Uploaded files get random names on disk, every access is checked against the owner, and
  downloads are served as attachments.
* Entities never live in pages: detachable models and form beans keep sessions small and fresh.
* Sort parameters from the UI are whitelisted before they reach JPQL.

The demo passwords are for learning only. Never ship default credentials.
