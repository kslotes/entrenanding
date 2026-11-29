---
title: Según la documentación del JDK, ¿para qué está pensado principalmente Optional?
type: multiple-choice
category: backend
stack: [java]
seniority: [ssr, sr]
fundamentals: true
concepts: [java-optional]
options:
  - id: a
    text: Como tipo de retorno de un método que puede no tener resultado
  - id: b
    text: Como tipo de los campos que pueden faltar en una entidad
  - id: c
    text: Como tipo de los parámetros opcionales de un método
  - id: d
    text: Para envolver colecciones que pueden estar vacías, como Optional<List<T>>
answer: a
---

La respuesta es **como tipo de retorno**. El Javadoc de `Optional` dice que está pensado principalmente para métodos donde hace falta representar "no hay resultado" y donde devolver `null` probablemente cause errores.

```java
Optional<User> findByEmail(String email);    // bien: la firma dice que puede no haber usuario

class User {
  private final String nickname;             // puede ser null dentro de la clase

  Optional<String> nickname() {              // pero el getter lo expone como Optional
    return Optional.ofNullable(nickname);
  }
}
```

**Las otras opciones:**

- **Campos**: `Optional` no implementa `Serializable`, así que rompe la serialización de la clase, y agrega un objeto por cada instancia. Lo habitual es guardar la referencia que puede ser `null` y exponer un getter que devuelva `Optional`, como arriba.
- **Parámetros**: obliga a quien llama a envolver cada argumento (`send(Optional.empty())`) y el parámetro igual podría recibir `null`. Es más claro tener dos métodos (sobrecarga) o aceptar `null` y documentarlo.
- **Colecciones**: una colección vacía ya representa "no hay elementos". `Optional<List<T>>` tiene dos formas de decir lo mismo (vacío y lista vacía); devuelve `List.of()`.
