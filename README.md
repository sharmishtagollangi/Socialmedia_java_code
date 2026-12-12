# SocialApp — Spring Boot + Java 21 + local MySQL (no containers)

A runnable starter social application with Spring MVC/Thymeleaf UI, REST endpoints, BCrypt authentication, JWT bearer tokens, posts, likes, comments, follows, search, pagination and local avatar uploads. It deliberately uses a local MySQL service; there are no Docker files or container dependencies.

## 1. Amazon Linux prerequisites

For Amazon Linux 2023:

```bash
sudo dnf update -y
sudo dnf install -y java-21-amazon-corretto-devel maven git
java -version
mvn -version
```

If your Amazon Linux image does not expose the Java 21 package, check available packages with `dnf search corretto` and install the matching Corretto 21 JDK package.

Install and start MySQL. The package name/repository can differ by Amazon Linux image and MySQL major version. For Oracle MySQL 8.0, add the official MySQL Yum repository first if `mysql-server` is not available in enabled repos:

```bash
sudo dnf install -y https://dev.mysql.com/get/mysql80-community-release-el9-1.noarch.rpm
sudo dnf install -y mysql-community-server
sudo systemctl enable --now mysqld
sudo systemctl status mysqld
sudo mysql --version
```

On images where `mysql-server` is provided directly, use `sudo dnf install -y mysql-server` instead. Amazon Linux 2 uses `yum` and may need the MySQL repository package compatible with EL7; do not blindly use the EL9 repo on AL2.

For a fresh MySQL install, obtain the temporary root password if the server generated one:
```bash
sudo grep 'temporary password' /var/log/mysqld.log
sudo mysql_secure_installation
```

## 2. Create database and least-privilege app account

```bash
sudo mysql -u root -p
```
Then run the SQL in `sql/setup.sql`, changing the example password. Or paste:
```sql
CREATE DATABASE IF NOT EXISTS socialapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'socialuser'@'localhost' IDENTIFIED BY 'YOUR_LONG_RANDOM_PASSWORD';
GRANT ALL PRIVILEGES ON socialapp.* TO 'socialuser'@'localhost';
FLUSH PRIVILEGES;
```
Verify:
```sql
SHOW CREATE DATABASE socialapp;
SELECT user,host FROM mysql.user WHERE user='socialuser';
```
`schema.sql` is intentionally not responsible for creating the database: MySQL must have the target database created before Spring can open its JDBC connection. Hibernate `ddl-auto: update` creates/updates application tables. The `DataSeeder` inserts demo users, posts, a comment, a like and a follow only when the user table is empty.

## 3. Configure and run

The repository includes `.env.example` as a template only. It contains no usable credentials. Copy it to `.env`, edit the values, and load it in your Bash session (Spring Boot does not automatically read a plain `.env` file):

```bash
cp .env.example .env
nano .env
# Generate a strong JWT secret and paste it into .env:
openssl rand -base64 48
# Load the variables into the current shell:
set -a
source .env
set +a
mkdir -p "$UPLOAD_DIR"
mvn clean package
java -jar target/socialapp-1.0.0.jar
```

`DB_PASSWORD` and `JWT_SECRET` are required configuration values; the application intentionally has no fallback passwords or JWT signing secret. Never commit `.env`. For a systemd deployment, use the root-readable environment file described below instead of storing secrets in the repository.
Open `http://YOUR_SERVER_PUBLIC_IP:8080`. Permit TCP/8080 in the EC2 security group only for trusted source IPs while testing. For production, put Nginx/ALB with HTTPS in front and do not expose the app port publicly.

Default JDBC URL requested:
`jdbc:mysql://localhost:3306/socialapp?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
The config appends `characterEncoding=utf8`. Keep MySQL/database/table charset `utf8mb4` for full Unicode and emoji support.

## 4. Demo account

The first startup seeds:
- `maya` / `DemoPass123!`
- `arjun` / `DemoPass123!`

Change/remove these demo credentials and seed data before production. Demo passwords are BCrypt-hashed in the database.

## 5. systemd deployment (optional)

Create a dedicated OS user and directories:
```bash
sudo useradd --system --home /opt/socialapp --shell /sbin/nologin socialapp
sudo mkdir -p /opt/socialapp /var/lib/socialapp/uploads /etc/socialapp
sudo chown -R socialapp:socialapp /opt/socialapp /var/lib/socialapp
sudo install -m 600 /dev/null /etc/socialapp/socialapp.env
sudo tee /etc/socialapp/socialapp.env >/dev/null <<'EOF'
DB_PASSWORD=YOUR_LONG_RANDOM_PASSWORD
JWT_SECRET=REPLACE_WITH_OUTPUT_OF_openssl_rand_base64_48
UPLOAD_DIR=/var/lib/socialapp/uploads
EOF
sudo chown root:root /etc/socialapp/socialapp.env
sudo chmod 600 /etc/socialapp/socialapp.env
```
Copy the built artifact:
```bash
sudo cp target/socialapp-1.0.0.jar /opt/socialapp/socialapp.jar
sudo chown socialapp:socialapp /opt/socialapp/socialapp.jar
sudo cp deploy/socialapp.service /etc/systemd/system/socialapp.service
sudo systemctl daemon-reload
sudo systemctl enable --now socialapp
sudo systemctl status socialapp
sudo journalctl -u socialapp -f
```
`DB_URL` and `DB_USERNAME` are in the unit file; secrets belong in the root-readable environment file. Check `systemctl status mysqld` if startup fails.

## 6. API quick reference

Authentication:
- `POST /api/auth/register` JSON `{ "username":"sam", "email":"sam@example.com", "password":"password123" }`
- `POST /api/auth/login` JSON `{ "username":"sam", "password":"password123" }` → JWT token

Use `Authorization: Bearer <token>` for REST requests. The server-rendered UI also supports Spring Security form login at `/login`.

Social:
- `GET /api/feed?following=false&page=0`
- `GET /api/feed?following=true&page=0`
- `POST /api/posts` `{ "content":"Hello #world" }`
- `PUT /api/posts/{id}` `{ "content":"Edited post" }` (author only)
- `DELETE /api/posts/{id}` (author only)
- `POST /api/posts/{id}/like` (toggle)
- `POST /api/posts/{id}/comments` `{ "content":"Nice post" }`
- `GET /api/posts/{id}/comments`
- `POST /api/users/{id}/follow` (toggle; cannot follow yourself)
- `GET /api/users/{id}/counts`
- `GET /api/search/posts?q=hello&page=0` (hashtag text can be searched as part of content)
- `GET /api/search/users?q=ma`
- `GET /api/me`, `PUT /api/me` `{ "bio":"..." }`
- `POST /api/me/avatar` multipart form field `file` (JPEG/PNG/WebP/GIF, max 5 MB)

## 7. Notes before production

- This is a runnable starter, not a hardened public social network. Add rate limiting, email verification/password reset, moderation/reporting, malware/content scanning for uploads, stricter image decoding and re-encoding, audit logging, refresh-token rotation, CORS policy, and operational backups before production.
- Avatar uploads are stored locally and served from `/uploads/**`; the upload directory must be writable by the service user. Do not allow uploaded HTML/SVG.
- API JWT endpoints are stateless-token compatible. The Thymeleaf pages use the standard Spring Security session login; registration returns a JWT for API clients and then directs the human user to `/login`.
- Hibernate `update` is convenient for this starter. For production schema evolution, use Flyway or Liquibase and set `ddl-auto: validate`.
- The app's feed endpoints return Spring `Page` JSON including pagination metadata. Hashtag search is implemented as case-insensitive content search; dedicated normalized hashtag indexing can be added for scale.
- Integration smoke test: `mvn test`. Tests require a reachable MySQL database matching the configured environment; configure test DB variables or add Testcontainers only if you later choose container-based testing. No containers are required to run this app.
