---
title: Este método promete un Optional, pero quien lo llama recibe un NullPointerException al usar isPresent(). Encuentra el error
type: spot-the-bug
category: backend
stack: [java]
seniority: [jr, ssr]
fundamentals: true
concepts: [java-optional]
language: java
code: |
  Optional<User> findByEmail(String email) {
      User user = usersByEmail.get(email);
      if (user == null) {
          return null;
      }
      return Optional.of(user);
  }
bugLine: 4
---

El error está en `return null`: un método que devuelve `Optional` nunca debe devolver `null`. Quien lo llama confía en el tipo y escribe `findByEmail(email).isPresent()`, y con un email que no existe recibe un `NullPointerException` al llamar `isPresent()` sobre `null`.

```java
findByEmail("nadie@example.com").isPresent(); // NullPointerException: el Optional es null
```

**Por qué es grave:** `Optional` existe para que la ausencia esté en el tipo y no haya que chequear `null`. Devolver `null` rompe esa promesa y además la esconde: quien lee la firma no tiene motivo para sospechar. La documentación de `Optional` lo dice explícitamente: una variable de tipo `Optional` nunca debería ser `null`, siempre debería apuntar a una instancia.

**La solución:** el caso "no hay" es un `Optional` vacío. Con `ofNullable`, las dos ramas se resuelven en una línea:

```java
Optional<User> findByEmail(String email) {
  return Optional.ofNullable(usersByEmail.get(email));
}
```

`Optional.of(user)` en la línea 6 no es el problema: ahí `user` ya se sabe que no es `null`.
