# Company Z Employee Management System

```
EMS/
├── src/                  the app (6 files)
│   ├── Main.java         console menus (login, HR admin menu, employee menu)
│   ├── DBConnection.java <- put your MySQL password here
│   ├── Auth.java         login check against the users table
│   ├── Employee.java     employee data + validation
│   ├── EmployeeDAO.java  search, add, update, delete, salary raises
│   └── PayrollDAO.java   pay history and reports
├── test/
│   └── EmployeeDAOTest.java   test cases T1–T11
├── lib/                  put the MySQL driver jar here
├── setup.sql             local DB: adds the missing tables/columns and the logins
└── full_database.sql     new DB (e.g. FreeSQLDatabase): builds every table + sample data
```

## 1. One-time setup

1. **Database:** in DBeaver, open `setup.sql` on `employeedata3` and run the whole script (Alt+X).
   It adds `states`, `cities`, `addresses`, `users`, and the DOB / phone / emergency contact /
   addressID columns on `employees`. Your existing data is not changed. Run it only once.
   Before running, change the `1` on the `employee1` line to a real empid.
2. **Driver:** download MySQL Connector/J from https://dev.mysql.com/downloads/connector/j/
   ("Platform Independent"), unzip, and put `mysql-connector-j-x.x.x.jar` in `lib/`.
3. **Password:** open `src/DBConnection.java` and set your MySQL user and password
   (the same ones you use in DBeaver).

## 2. Run the app (from the EMS folder)

```
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" Main
```
On a Mac, use `out:lib/*` (colon instead of semicolon).

**IntelliJ:** open the EMS folder → right-click `src` → Mark Directory as → Sources Root → right-click `test`
→ Mark Directory as → Test Sources Root → File → Project Structure → Modules → Dependencies → + → JARs →
pick the jar in `lib/` → run `Main`.

Logins: **admin / Admin@123** (HR Admin) and **employee1 / Pass@123** (employee).

Your existing employees have no date of birth yet. Use the HR Admin menu option 1 (search → edit)
to add DOBs, then searching by DOB will work.

## 3. Run the tests

```
javac -cp "lib/*" -d out src/*.java test/*.java
java -cp "out;lib/*" EmployeeDAOTest
```
The tests add three temporary employees, run T1–T11, and then roll everything back, so your data
is not changed. They need `setup.sql` to have been run first.

## Common errors

| Error | Fix |
|---|---|
| No suitable driver found | The jar is not in `lib/` or not on the classpath |
| Access denied for user | Wrong user/password in `DBConnection.java` |
| Communications link failure | MySQL is not running, or the port isn't 3306 |
| Unknown column 'DOB' / Table 'users' doesn't exist | `setup.sql` has not been run yet |
| Duplicate column name 'DOB' (in DBeaver) | `setup.sql` was already run; nothing to do |
