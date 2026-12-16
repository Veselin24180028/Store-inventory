# Управление на стоки в магазин (Java Swing + MySQL)

Десктоп приложение на **Java (Swing)** за управление на наличности и артикули в магазин, свързано с **MySQL Server** чрез JDBC.

## Функционалности
* **Преглед на стоки (`SELECT`)** – визуализация на всички налични стоки в таблица с възможност за обновяване.
* **Добавяне на стока (`INSERT`)** – въвеждане на нова стока (наименование, категория, цена и количество) с валидация на данните.
* **Редакция на стока (`UPDATE`)** – зареждане на съществуваща стока по `ID` и промяна на нейните данни.
* **Изтриване на стока (`DELETE`)** – премахване на стока по `ID` или чрез избор от таблицата с потвърждение.

## Структура на проекта
* `src/Main.java` – входна точка на приложението.
* `src/MainFrame.java` – графичен потребителски интерфейс (меню и панели за отделните операции).
* `src/Product.java` – модел на стока (`Id`, `ProductName`, `Category`, `Price`, `Quantity`).
* `src/ProductDAO.java` – слой за достъп до базата данни (CRUD операции с `PreparedStatement`).
* `src/DatabaseConnection.java` – конфигурация и осъществяване на връзката с MySQL.
* `lib/mysql-connector-j-*.jar` – MySQL JDBC драйвер.
* `database.sql` – SQL скрипт за създаване на базата данни и таблицата.

## Изисквания
* **Java JDK 11** или по-нова версия
* **MySQL Server** (или XAMPP / MariaDB)
* **MySQL Connector/J** (`mysql-connector-j-*.jar`)

## Инсталация и стартиране

### 1. Създаване на базата данни
Стартирайте локалния MySQL сървър и изпълнете съдържанието на `database.sql`:

```sql
CREATE DATABASE StoreDB;
USE StoreDB;

CREATE TABLE Products (
    Id INT AUTO_INCREMENT PRIMARY KEY,
    ProductName VARCHAR(100) NOT NULL,
    Category VARCHAR(50) NOT NULL,
    Price DECIMAL(10, 2) NOT NULL,
    Quantity INT NOT NULL
);
```

### 2. Настройка на връзката с базата данни
Отворете `DatabaseConnection.java` и проверете настройките за достъп до вашия MySQL сървър:
* `HOST` – адрес на сървъра (по подразбиране `localhost`)
* `PORT` – порт на MySQL (по подразбиране `3306`)
* `DATABASE_NAME` – `StoreDB`
* `USER` – потребителско име (напр. `root`)
* `PASSWORD` – парола за достъп (при XAMPP по подразбиране е празен низ `""`)

### 3. Добавяне на JDBC драйвера и стартиране (VS Code)
1. Отворете папката на проекта във **Visual Studio Code**.
2. В панела **JAVA PROJECTS** → **Referenced Libraries** се уверете, че е добавен `mysql-connector-j-*.jar` от папка `lib/`.
3. Отворете `Main.java` и стартирайте програмата (**Run** / `F5`).