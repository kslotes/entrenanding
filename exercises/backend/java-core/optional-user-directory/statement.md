---
title: Directorio de usuarios con Optional
category: backend
stack: [java]
seniority: [jr, ssr]
fundamentals: true
concepts: [java-optional]
---

Construye `UserDirectory`, un directorio que busca usuarios por email. Buscar algo que puede no existir es de lo más común en un backend, y es justo donde un `null` mal manejado termina en un `NullPointerException` en producción.

## Teoría

Antes de empezar, lee el concepto en el que se apoya este ejercicio:

- [Optional en Java](../../../../src/content/concepts/java-optional.md)

## Qué implementar

Edita `src/main/java/.../directory/UserDirectory.java` hasta que pasen todos los tests de `UserDirectoryTest`. La clase `User` ya está completa: su apodo es opcional y `nickname()` lo devuelve como `Optional<String>`.

- `new UserDirectory(users)` recibe los usuarios del directorio.
- `findByEmail(email)` devuelve el usuario con ese email, sin distinguir mayúsculas ni espacios alrededor. Si no existe o el email es `null`, devuelve un `Optional` vacío, nunca `null`.
- `displayName(email)` devuelve el apodo del usuario si tiene uno que no esté en blanco; si no, su nombre; y si el usuario no existe, `"Invitado"`.
- `require(email)` devuelve el usuario o lanza `IllegalArgumentException` con el email en el mensaje.

Intenta resolverlo sin `isPresent()`, `get()` ni chequeos de `null` sobre los resultados.

## Ejecutar los tests

Desde `exercises/backend`:

```sh
./mvnw -pl java-core/optional-user-directory test
```

En Windows, usa `mvnw.cmd` en lugar de `./mvnw`.

## Pistas

- ¿Qué devuelve `Map.get` si la clave no existe? ¿Cómo lo conviertes en un `Optional`?
- `user.nickname()` ya devuelve un `Optional`. ¿Qué pasa si lo usas dentro de `map`? ¿Y dentro de `flatMap`?
- ¿Qué método de `Optional` te deja probar otra fuente de valor solo si la primera quedó vacía?

La solución de referencia está en `solution/`, comentada para que aprendas de ella. Inténtalo primero y después compara.
