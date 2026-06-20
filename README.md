# Video Library System (VLS) – Lab 5
## Distributed JavaFX + MySQL + RMI  |  Flat file structure

---

## All files in one folder

```
VLS/
├── DatabaseHelper.java     ← MySQL connection + table initialisation
├── VLSService.java         ← RMI remote interface
├── VLSServiceImpl.java     ← Server-side SQL implementation
├── VLSServer.java          ← Server entry point (starts RMI registry)
├── AdminClient.java        ← Admin JavaFX app  (Genres · Movies · Customers)
├── CustomerClient.java     ← Customer JavaFX app (Rentals)
└── README.md
```

> No packages are used — all classes live in the default package so the
> folder contains exactly one level of `.java` files.

---

## MySQL Setup

### 1 – Edit DatabaseHelper.java

Open `DatabaseHelper.java` and update the four constants at the top:

```java
private static final String DB_HOST = "localhost";   // ← server IP if remote
private static final String DB_PORT = "3306";
private static final String DB_USER = "root";
private static final String DB_PASS = "password";    // ← your MySQL password
```

The database **`vls_db`** and all four tables are created automatically when
the server starts for the first time.

### 2 – MySQL JDBC driver

Download `mysql-connector-j-8.x.x.jar` from:
https://dev.mysql.com/downloads/connector/j/

Place the JAR in the `VLS/` folder alongside the source files.

---

## Dependencies

| Dependency | Download |
|------------|----------|
| Java 11+   | https://adoptium.net |
| JavaFX 17+ | https://openjfx.io   |
| MySQL Connector/J | https://dev.mysql.com/downloads/connector/j/ |

---

## Compile (run from inside the `VLS/` folder)

```bash
javac --module-path /path/to/javafx/lib \
      --add-modules javafx.controls \
      -cp mysql-connector-j-8.x.x.jar \
      DatabaseHelper.java \
      VLSService.java \
      VLSServiceImpl.java \
      VLSServer.java \
      AdminClient.java \
      CustomerClient.java
```

---

## Run

### Server machine

```bash
java --module-path /path/to/javafx/lib \
     --add-modules javafx.controls \
     -cp .:mysql-connector-j-8.x.x.jar \
     VLSServer
```

Note the server's IP address (e.g. `192.168.1.10`).

### Client 1 – Admin

```bash
java --module-path /path/to/javafx/lib \
     --add-modules javafx.controls \
     -cp .:mysql-connector-j-8.x.x.jar \
     AdminClient 192.168.1.10
```

### Client 2 – Customer

```bash
java --module-path /path/to/javafx/lib \
     --add-modules javafx.controls \
     -cp .:mysql-connector-j-8.x.x.jar \
     CustomerClient 192.168.1.10
```

> **Windows:** replace `:` with `;` in the `-cp` argument.

---

## Generate Javadoc

```bash
javadoc --module-path /path/to/javafx/lib \
        --add-modules javafx.controls \
        -cp mysql-connector-j-8.x.x.jar \
        -d docs \
        DatabaseHelper.java VLSService.java VLSServiceImpl.java \
        VLSServer.java AdminClient.java CustomerClient.java
```

Open `docs/index.html` in a browser.

---

## Role summary

| Machine  | Run             | Permissions                              |
|----------|-----------------|------------------------------------------|
| Server   | VLSServer       | Hosts MySQL DB + RMI service             |
| Client 1 | AdminClient     | Register/remove Genres, Movies, Customers|
| Client 2 | CustomerClient  | Rent movies, Return movies               |

---

## Common errors

| Error | Fix |
|-------|-----|
| `JavaFX runtime components are missing` | Add `--module-path` and `--add-modules` flags |
| `Connection refused` (RMI port 1099) | Ensure VLSServer is running; open port 1099 in firewall |
| `Communications link failure` (MySQL) | Check DB_HOST / DB_PASS in DatabaseHelper.java; ensure MySQL is running |
| `No suitable driver` | Add `mysql-connector-j.jar` to `-cp` |
