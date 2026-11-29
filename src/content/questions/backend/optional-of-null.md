---
title: ¿Qué pasa al ejecutar Optional.of(null)?
type: multiple-choice
category: backend
stack: [java]
seniority: [jr]
fundamentals: true
concepts: [java-optional]
options:
  - id: a
    text: Devuelve un Optional vacío
  - id: b
    text: Lanza NullPointerException
  - id: c
    text: Devuelve un Optional que contiene null
  - id: d
    text: Lanza NoSuchElementException
answer: b
---

La respuesta es **`NullPointerException`**: `Optional.of` exige un valor que no sea `null` y falla en el momento de crearlo. Para aceptar un valor que puede ser `null`, se usa `Optional.ofNullable`.

```java
Optional.of("ana");        // Optional[ana]
Optional.of(null);         // NullPointerException

Optional.ofNullable(null); // Optional.empty
Optional.ofNullable("ana"); // Optional[ana]
```

**Por qué hay dos métodos:** `of` expresa "sé que este valor existe". Si resulta ser `null`, es un bug, y conviene que falle ahí mismo y no más adelante. `ofNullable` sirve para adaptar código que devuelve `null` para decir "no hay", como `Map.get`:

```java
Optional<User> findById(String id) {
  return Optional.ofNullable(usersById.get(id));
}
```

**Las otras opciones:**

- Optional vacío: es lo que hace `Optional.ofNullable(null)`, no `of`.
- Optional que contiene `null`: no existe. Un `Optional` presente nunca contiene `null`, esa es su garantía.
- `NoSuchElementException`: la lanza `get()` (u `orElseThrow()`) sobre un `Optional` vacío, no la creación.
