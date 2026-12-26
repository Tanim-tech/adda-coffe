# Adda Coffee ☕
Coffee shop er demo website (Java backend, HTML/CSS/JavaScript frontend). Dokan ta kalponik.

## Chalano
JDK 21 ba tar porer version lagbe. Ei folder e terminal khule:

    javac -encoding UTF-8 -d out src/coffee/*.java
    java -cp out coffee.Server

Browser e http://localhost:8080 khulun.

## Owner er order list
Server chalanor age password set korun (kompokhe 8 character):

    Windows PowerShell:  $env:ADMIN_PASSWORD="nijer-password"
    Windows CMD:         set ADMIN_PASSWORD=nijer-password
    Mac / Linux:         export ADMIN_PASSWORD="nijer-password"

Tarpor http://localhost:8080/admin , user name: admin

## Test
    javac -encoding UTF-8 -d out src/coffee/*.java test/coffee/*.java
    java -cp out coffee.OrderServiceTest

## Kon file ki kore
| File | Kaj | Java concept |
|---|---|---|
| MenuItem.java | Ekta menu item | record |
| Menu.java | Menu ar dam | Map, List, static |
| OrderService.java | Order er niyom, file e save | class, loop, exception, file |
| Server.java | Web request er uttor | switch, HTTP |

Shekhar order: MenuItem, Menu, OrderService, Server.

## Simabaddhota
Demo project: shudhu nijer computer e chole, file e data rakhe (database nai), online payment nai.
Internet e dite hole HTTPS, database ar Java hosting lagbe. Spring Boot use kora hoy ni.

AI (Claude) er sahajjo niye banano.
