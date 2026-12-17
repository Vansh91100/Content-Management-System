# Simple CMS (Spring Boot)

A standalone CMS: secure admin login, page create/edit/publish/delete, image upload and media library,
database storage, and a responsive admin dashboard. A public site renders published pages.

**Stack:** Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, Thymeleaf, H2 (default) or MySQL.

## Run it

Requirements: JDK 17+ and Maven 3.8+.

    mvn spring-boot:run

Open:
- Public site: http://localhost:8080/
- Admin: http://localhost:8080/admin  (redirects to /login)

Default login: `admin` / `admin123`

Set your own before first run (the admin is created only if no admin exists):

    # macOS/Linux
    CMS_ADMIN_USERNAME=me CMS_ADMIN_PASSWORD='a-long-password' mvn spring-boot:run
    # Windows PowerShell
    $env:CMS_ADMIN_PASSWORD='a-long-password'; mvn spring-boot:run

Build a jar: `mvn clean package` then `java -jar target/simple-cms-1.0.0.jar`

## Data and files
- Database: file-based H2 in `./data/cmsdb` (created automatically).
- Uploads: `./uploads` (change with `cms.upload-dir`). Served at `/uploads/<uuid>.<ext>`.
- Both folders are git-ignored. Back them up together.

## Use MySQL instead
Start MySQL, then:

    DB_USER=root DB_PASSWORD=yourpass mvn spring-boot:run -Dspring-boot.run.profiles=mysql

The `cms` database and tables are created automatically.

## Features and where they live
| Requirement | Implementation |
|---|---|
| Secure admin login | `SecurityConfig`: form login, BCrypt hashes, `/admin/**` requires ROLE_ADMIN, CSRF on, session cookie HttpOnly |
| Create / edit / publish / delete pages | `AdminPageController`, `admin/pages.html`, `admin/page-form.html` |
| Image upload + media management | `AdminMediaController`, `StorageService`, `admin/media.html` |
| Database storage | JPA entities `CmsPage`, `MediaFile`, `AdminUser` |
| Responsive dashboard | `admin.css` (sidebar collapses to a menu under 820px) |

## Security notes
- Uploads: extension whitelist (jpg, png, gif, webp), content type must match, files renamed to random UUIDs, 5 MB limit, SVG refused.
- Page content is HTML and is rendered unescaped. That is safe only because admins are trusted. If you add non-admin authors, sanitize it (for example with OWASP Java HTML Sanitizer).
- Change the default password and serve over HTTPS in production (set `server.servlet.session.cookie.secure=true`).

## Possible next steps
Rich text editor, page versioning, roles beyond one admin, login rate limiting, tests.
