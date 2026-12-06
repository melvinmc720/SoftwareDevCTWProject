# Company Z Employee Management System

The Java console application gives HR administrators employee maintenance, salary adjustments and payroll reporting. General employees can look up their own record and pay history.

## Start on Codex Cloud

From the project checkout, run:

```sh
/workspace/ems-cloud/ems run
/workspace/ems-cloud/ems test
```

The helper builds the checked-out sources with Java 21 and starts MySQL 8.4 with the sample database. The first start seeds a dedicated container. Subsequent starts reuse its database.

## Start on macOS, Linux or Windows

1. Install a **JDK 21** and MySQL. Verify both `java -version` and `javac -version`.
2. In DBeaver, MySQL Workbench or the MySQL client, create a **new, disposable** schema called `ems_demo` and run `full_database.sql` against it. The script drops and recreates the application's tables in the selected schema. The `setup.sql` script is a separate, one-time extension for the original course database.
3. Configure a MySQL account with read and write access to that schema. For remote servers, retain TLS and configure the server trust chain and hostname verification.
4. From this folder, configure the connection and build from source using the Connector/J already in `lib/`.

macOS or Linux:

```sh
export EMS_DB_URL='jdbc:mysql://127.0.0.1:3306/ems_demo'
export EMS_DB_USER='your_mysql_user'
printf 'MySQL password: '
IFS= read -rs EMS_DB_PASSWORD
printf '\n'
export EMS_DB_PASSWORD
mkdir -p build
javac --release 21 -cp 'lib/*' -d build src/*.java test/*.java
java -cp 'build:lib/*' Main
java -cp 'build:lib/*' EmployeeDAOTest
```

Windows PowerShell:

```powershell
$env:EMS_DB_URL = 'jdbc:mysql://127.0.0.1:3306/ems_demo'
$env:EMS_DB_USER = 'your_mysql_user'
$env:EMS_DB_PASSWORD = Read-Host 'MySQL password' -MaskInput
New-Item -ItemType Directory -Force build | Out-Null
javac --release 21 -cp 'lib/*' -d build (Get-ChildItem src/*.java,test/*.java).FullName
java -cp 'build;lib/*' Main
java -cp 'build;lib/*' EmployeeDAOTest
```

The classpath separator is `:` on macOS and Linux and `;` on Windows. The old Java 24 IntelliJ output was removed. For IntelliJ, select an installed JDK 21 as the Project SDK, set the same environment variables in your run configuration, and run `Main` or `EmployeeDAOTest`.

## Demo and checks

| Login | Password | Role |
| --- | --- | --- |
| `admin` | `Admin@123` | HR administrator |
| `jsmith` | `Pass@123` | General employee with ID 1 |

These accounts are for the seed data. For a payroll report, use November 2026 (`2026-11`). EmployeeDAOTest creates temporary employee and payroll rows in a transaction, runs T1–T11 and rolls back. A failed test causes a nonzero exit status.

The application expects unique keys on `cities.city_name` and `addresses(street, cityID, stateID, zip)`. Both supplied SQL setup paths create them for fresh tables. For a database initialized with an older version of the project, back it up and consolidate any duplicate cities and addresses while preserving employee references before adding the indexes. Use the fresh schema above for the demo.
