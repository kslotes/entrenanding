---
title: Configuración por capas con Optional
category: backend
stack: [java]
seniority: [jr, ssr]
fundamentals: true
concepts: [java-optional, java-exceptions]
---

Construye `Settings`, que resuelve la configuración de una aplicación desde dos fuentes en orden de prioridad: primero los overrides (por ejemplo, argumentos de línea de comandos) y después las variables de entorno. Así funcionan Spring Boot y casi cualquier framework, y cada valor puede faltar, estar en blanco o no tener el formato esperado.

## Teoría

Antes de empezar, lee los conceptos en los que se apoya este ejercicio:

- [Optional en Java](../../../../src/content/concepts/java-optional.md)
- [Excepciones en Java](../../../../src/content/concepts/java-exceptions.md)

## Qué implementar

Edita `src/main/java/.../settings/Settings.java` hasta que pasen todos los tests de `SettingsTest`.

- `new Settings(overrides, environment)` recibe las dos fuentes como `Map<String, String>`.
- `get(key)` devuelve el valor del override si existe y, si no, el de la variable de entorno. Quita los espacios alrededor; un valor en blanco cuenta como ausente. Si no está en ninguna fuente, devuelve un `Optional` vacío.
- `getInt(key)` devuelve el valor convertido a entero, o vacío si no existe o no es un número.
- `port()` devuelve el entero de la clave `port` si está entre 1 y 65535; si no, `8080`.
- `secret(key, vault)` devuelve el valor de la clave o, si falta, el que da `vault`. Consultar el vault es costoso: solo se debe llamar si el valor falta.

Intenta resolverlo sin `isPresent()`, `get()` ni chequeos de `null` sobre los resultados.

## Ejecutar los tests

Desde `exercises/backend`:

```sh
./mvnw -pl java-core/optional-settings test
```

En Windows, usa `mvnw.cmd` en lugar de `./mvnw`.

## Pistas

- `Integer.parseInt("four")` lanza una excepción. ¿Cómo la conviertes en un `Optional` vacío para poder encadenarla con `flatMap`?
- ¿Qué diferencia hay entre `orElse(vault.get())` y `orElseGet(vault)`? ¿Cuál llama al vault aunque el valor exista?
- ¿Con qué método descartas un puerto fuera de rango sin escribir un `if`?

La solución de referencia está en `solution/`, comentada para que aprendas de ella. Inténtalo primero y después compara.
