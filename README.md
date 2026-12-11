# SocialApp — Spring Boot, Java 21, and local MySQL

A runnable starter social application with Spring MVC/Thymeleaf UI, REST endpoints, BCrypt authentication, JWT bearer tokens, posts, likes, comments, follows, search, pagination, and local avatar uploads. It uses a local MySQL service; Docker is not required.

## Features
- Register/login with BCrypt password hashing and JWT API authentication
- Create, edit, delete, like, and comment on posts
- Follow/unfollow users and view follower/following counts
- Feed pagination and user/post search
- Thymeleaf pages for registration, login, and feed
- Local avatar uploads with a 5 MB limit and image content-type allowlist

## Architecture
- Java 21 + Spring Boot 3.4.5
- Spring Web, Spring Security, Spring Data JPA, Thymeleaf, Bean Validation
- MySQL 8-compatible JDBC driver
- Maven build
- JWT filter/service and BCrypt password encoder
- Local filesystem uploads (configure with UPLOAD_DIR)

## Prerequisites
- JDK 21
- Maven 3.8+
- MySQL 8.x running locally
- Git

## Local MySQL setup (no Docker)
Log in to MySQL as an administrator and create the database and application account:

```sql
CREATE DATABASE IF NOT EXISTS socialapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'socialuser'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';
GRANT ALL PRIVILEGES ON socialapp.* TO 'socialuser'@'localhost';
FLUSH PRIVILEGES;
```

Update the password in your environment configuration. Hibernate creates/updates the application tables on startup.

## Configure and run locally
Copy the example environment file and edit the values:

```bash
cp .env.example .env
# Edit DB_PASSWORD and generate JWT_SECRET:
openssl rand -base64 48
```

Spring Boot does not automatically load a plain `.env` file. Export its variables into your shell:

```bash
set -a
source .env
set +a
mkdir -p "$UPLOAD_DIR"
mvn clean package
java -jar target/socialapp-1.0.0.jar
```

Open http://localhost:8080.

Required variables:
- `DB_URL`: JDBC URL (defaults to local socialapp database)
- `DB_USERNAME`: MySQL application username
- `DB_PASSWORD`: MySQL application password (required)
- `JWT_SECRET`: strong random signing secret (required)
- `JWT_EXPIRATION_MS`: token lifetime in milliseconds
- `UPLOAD_DIR`: local upload directory

Never commit `.env`, real passwords, private keys, or production secrets. `.gitignore` excludes local environment files and generated uploads.

## Amazon Linux 2023 setup
Install Java 21, Maven, and Git:

```bash
sudo dnf update -y
sudo dnf install -y java-21-amazon-corretto-devel maven git
java -version
mvn -version
```

For Oracle MySQL 8.0, install the official EL9 repository package if MySQL is not available in enabled repositories:

```bash
sudo dnf install -y https://dev.mysql.com/get/mysql80-community-release-el9-1.noarch.rpm
sudo dnf install -y mysql-community-server
sudo systemctl enable --now mysqld
sudo systemctl status mysqld
```

If your Amazon Linux image provides `mysql-server` directly, use that package instead. Do not use the EL9 repository package on Amazon Linux 2.

Create the database/user using the SQL above, then configure the environment variables. Build and run:

```bash
mvn clean package
java -jar target/socialapp-1.0.0.jar
```

For EC2 testing, allow TCP/8080 only from trusted source IPs. For production, put Nginx or an ALB with HTTPS in front of the app.

## Optional systemd deployment
The repository includes `deploy/socialapp.service`. Create a dedicated service user and store secrets outside the repository in `/etc/socialapp/socialapp.env` with root-only permissions. Set `DB_PASSWORD`, `JWT_SECRET`, and `UPLOAD_DIR` in that file, install the unit under `/etc/systemd/system/`, then run:

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now socialapp
sudo systemctl status socialapp
sudo journalctl -u socialapp -f
```

## API quick reference
- `POST /api/auth/register` — register with username, email, password
- `POST /api/auth/login` — receive a JWT
- `GET /api/feed?following=false&page=0` — feed
- `POST /api/posts` — create a post
- `PUT /api/posts/{id}` / `DELETE /api/posts/{id}` — edit/delete own post
- `POST /api/posts/{id}/like` — toggle like
- `POST /api/posts/{id}/comments` — add comment
- `POST /api/users/{id}/follow` — toggle follow
- `GET /api/search/posts?q=hello&page=0` — search posts
- `GET /api/search/users?q=ma` — search users
- `GET /api/me` and `PUT /api/me` — current profile
- `POST /api/me/avatar` — upload avatar (multipart field `file`)

Use `Authorization: Bearer <token>` for JWT-protected API calls.

## Demo data and production notes
The starter seeds demo users `maya` and `arjun` with password `DemoPass123!` when the user table is empty. Change/remove demo credentials and seed data before production.

This is a learning/starter project, not a hardened public social network. Before production, add rate limiting, email verification/password reset, moderation/reporting, malware scanning and image re-encoding for uploads, audit logging, refresh-token rotation, explicit CORS policy, backups, and database migration tooling (Flyway/Liquibase). Integration tests require a reachable configured MySQL database.
