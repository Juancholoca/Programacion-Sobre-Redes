# Batalla Naval - Cliente/Servidor TCP

Proyecto Java de Batalla Naval para dos jugadores por consola.

## Requisitos

- JDK 17 o superior.
- Puerto TCP 5000 disponible en el equipo que ejecuta el servidor.
- Para Docker: Docker Engine y Docker Compose.

## Compilar sin Maven

Desde la carpeta `batalla_nabal`:

```bash
mkdir out
javac -encoding UTF-8 -d out src/main/java/batallanaval/*.java
```

## Ejecutar el servidor

```bash
java -cp out batallanaval.Servidor
```

## Ejecutar cada cliente

En dos consolas distintas, ejecutar:

```bash
java -cp out batallanaval.Cliente
```

Ingresar la IP del equipo donde se ejecuta el servidor. Si cliente y servidor están en el mismo equipo, usar `127.0.0.1`.

También se puede iniciar el cliente mediante `batallanaval.BatallaNavalApp`.

## Docker

Desde esta carpeta, construir e iniciar el servidor:

```bash
docker compose up --build
```

El servidor escucha en el puerto TCP 5000. Los clientes deben conectarse a la IP del equipo que ejecuta Docker y al puerto 5000.

## Entrada por teclado

El proyecto no utiliza `Scanner`. La lectura de consola se realiza con `BufferedReader` e `InputStreamReader`.
