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
  static String loadDefault() {
      System.out.println("loading default");
      return "guest";
  }

  public static void main(String[] args) {
      Optional<String> user = Optional.of("ana");

      System.out.println(user.orElse(loadDefault()));
      System.out.println(user.orElseGet(() -> loadDefault()));
  }
expectedOutput: |-
  loading default
  ana
  ana
---

Imprime `loading default`, `ana` y `ana`. El `Optional` está presente en los dos casos, pero `orElse` igual ejecuta `loadDefault()`; `orElseGet` no.

```java
user.orElse(loadDefault());
// 1) Java evalúa el argumento antes de llamar a orElse: imprime "loading default"
// 2) orElse ve que hay valor y descarta "guest": devuelve "ana"

user.orElseGet(() -> loadDefault());
// 1) el argumento es una lambda: crearla no ejecuta loadDefault
// 2) orElseGet ve que hay valor y nunca llama al supplier: devuelve "ana"
```

**Por qué funciona así:** `orElse` recibe un **valor**, y en Java los argumentos se evalúan siempre antes de entrar al método. `orElseGet` recibe un `Supplier`, una función que solo se ejecuta si el `Optional` está vacío.

**Por qué importa:** si el valor por defecto es costoso o tiene efectos (una consulta a la base de datos, una llamada HTTP, crear un registro), con `orElse` lo haces en todos los casos. Con una constante como `orElse("guest")` da igual.

**Las respuestas tentadoras:**

- Solo `ana` dos veces: supone que `orElse` no evalúa su argumento si hay valor, pero el argumento se calcula antes de que `orElse` pueda mirar el `Optional`.
- `loading default` dos veces: supone que `orElseGet` también ejecuta el supplier, pero solo lo llama cuando está vacío.
