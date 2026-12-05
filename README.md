# Portfolio

Personal portfolio served by Spring Boot (Java 21), with a contact-form API.

## Run

    ./mvnw spring-boot:run        # http://localhost:8080  (Windows: .\mvnw.cmd spring-boot:run)
    ./mvnw test

## Photos

The cut-out lives in `src/main/resources/static/img/`: `profile.png` (cover). Strip location data from any replacement.

## Contact form email

Set these environment variables where the app runs. Never commit them.

    CONTACT_RECIPIENT=<where messages arrive>
    SPRING_MAIL_HOST=smtp.gmail.com
    SPRING_MAIL_PORT=587
    SPRING_MAIL_USERNAME=<sender account>
    SPRING_MAIL_PASSWORD=<app password>
    SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH=true
    SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE=true

Without them the form tells the visitor the message was not sent and points to email.

## Deploy

Any host that runs a Dockerfile will do. The app reads `PORT`.

## Deployment

Every push to `main` runs the tests and publishes the site to GitHub Pages
(`.github/workflows/pages.yml`): https://nandananandy.github.io/MySite/

GitHub Pages serves static files only, so the published copy shows an email link instead of the
contact form. The form works when the Spring Boot app runs.
