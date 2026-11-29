---
title: ¿Qué imprime este programa?
type: predict-output
category: backend
stack: [java]
seniority: [jr, ssr]
fundamentals: true
concepts: [java-optional]
language: java
code: |
  static int nameLength(String raw) {
      return Optional.ofNullable(raw)
          .map(String::strip)
          .filter(name -> !name.isEmpty())
          .map(String::length)
          .orElse(-1);
  }

  public static void main(String[] args) {
      System.out.println(nameLength("  ana "));
      System.out.println(nameLength("   "));
      System.out.println(nameLength(null));
  }
expectedOutput: |-
  3
  -1
  -1
---

Imprime `3`, `-1` y `-1`. Cada paso de la cadena solo se ejecuta si el `Optional` sigue presente; en cuanto queda vacío, los pasos siguientes se saltan y `orElse` devuelve `-1`.

```java
nameLength("  ana ");
// ofNullable -> Optional[  ana ]
// map(strip) -> Optional[ana]
// filter     -> Optional[ana]   (no está vacío)
// map(length)-> Optional[3]     -> orElse devuelve 3

nameLength("   ");
// map(strip) -> Optional[]      (un String vacío, pero el Optional está presente)
// filter     -> Optional.empty  (no cumple la condición)
// map(length)-> no se ejecuta   -> orElse devuelve -1

nameLength(null);
// ofNullable -> Optional.empty
// map, filter y map no se ejecutan -> orElse devuelve -1
```

**Por qué funciona así:** `map` y `filter` devuelven un nuevo `Optional` y, si el original está vacío, no llaman a la función. Así se encadenan transformaciones sin un `if (x != null)` en cada paso, igual que en un `Stream`.

**Las respuestas tentadoras:**

- `0` en la segunda línea: confunde un `Optional` que contiene `""` con uno vacío. Después de `strip` el `Optional` sigue presente con `""`; lo vacía el `filter`.
- Una excepción en la tercera línea: `ofNullable(null)` no falla, devuelve `Optional.empty()`. La que falla con `null` es `Optional.of`.
