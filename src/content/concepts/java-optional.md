---
title: Optional en Java
stack: [java]
references:
  - title: "Optional (Java SE 25)"
    url: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Optional.html
  - title: "OptionalInt (Java SE 25)"
    url: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/OptionalInt.html
  - title: "Stream.findFirst (Java SE 25)"
    url: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/Stream.html#findFirst()
---

## El problema: `null` no dice nada

Un método que busca algo puede no encontrarlo. La forma clásica de avisarlo es devolver `null`:

```java
Customer findCustomer(String id) {
  return customers.get(id); // null si no existe
}

String city = findCustomer("42").getAddress().getCity(); // NullPointerException si no existe
```

La firma `Customer findCustomer(String id)` no dice que el resultado puede faltar. Quien llama tiene que leer la implementación o la documentación, y si se olvida del chequeo, el error aparece en producción como un `NullPointerException` lejos de donde se originó.

`Optional<T>` hace explícita la ausencia **en el tipo**: un `Optional<Customer>` es una caja que contiene un `Customer` o está vacía. El compilador no te deja usar el `Customer` sin abrir la caja primero, y para abrirla tienes que decidir qué hacer si está vacía.

## Primero, los términos

- **Presente**: el `Optional` contiene un valor (nunca `null`).
- **Vacío** (_empty_): el `Optional` no contiene nada.
- **Valor por defecto**: lo que usas en lugar del valor cuando el `Optional` está vacío.
- **Evaluación perezosa** (_lazy_): calcular algo solo cuando hace falta, no antes. En `Optional`, los métodos que reciben un `Supplier` o una función son perezosos.

## Crear un Optional

| Método                   | Con un valor        | Con `null`                   |
| ------------------------ | ------------------- | ---------------------------- |
| `Optional.of(value)`     | `Optional` presente | lanza `NullPointerException` |
| `Optional.ofNullable(v)` | `Optional` presente | `Optional` vacío             |
| `Optional.empty()`       | —                   | `Optional` vacío (sin valor) |

Usa `of` cuando sabes que el valor no es `null` (si lo es, es un bug y conviene enterarse ahí mismo). Usa `ofNullable` para adaptar código que puede devolver `null`, como `Map.get`:

```java
Optional<Customer> findCustomer(String id) {
  return Optional.ofNullable(customers.get(id));
}
```

Muchas APIs del JDK ya devuelven `Optional`: `Stream.findFirst`, `Stream.max`, `Stream.reduce` sin identidad, entre otras.

## Sacar el valor

### La forma que conviene evitar: `isPresent` + `get`

```java
Optional<Customer> customer = findCustomer(id);
if (customer.isPresent()) {
  send(customer.get());
}
```

Funciona, pero es un `if (x != null)` con más pasos. Y `get()` sobre un `Optional` vacío lanza `NoSuchElementException`, así que olvidarse del `isPresent` es el mismo bug que antes con otro nombre. Desde Java 10 existe `orElseThrow()` sin argumentos, que hace lo mismo que `get()` pero con un nombre que deja claro que puede lanzar.

### Las formas idiomáticas

| Método                           | Si está presente        | Si está vacío                           |
| -------------------------------- | ----------------------- | --------------------------------------- |
| `orElse(other)`                  | devuelve el valor       | devuelve `other`                        |
| `orElseGet(supplier)`            | devuelve el valor       | llama a `supplier` y devuelve eso       |
| `orElseThrow(exceptionSupplier)` | devuelve el valor       | lanza la excepción que crea el supplier |
| `ifPresent(action)`              | ejecuta `action(valor)` | no hace nada                            |
| `ifPresentOrElse(action, other)` | ejecuta `action(valor)` | ejecuta `other`                         |

```java
String name = findCustomer(id).map(Customer::name).orElse("Invitado");

Customer customer = findCustomer(id)
    .orElseThrow(() -> new IllegalArgumentException("No existe el cliente " + id));

findCustomer(id).ifPresentOrElse(this::send, () -> log.warn("Cliente {} no encontrado", id));
```

### `orElse` frente a `orElseGet`: cuándo se evalúa el valor por defecto

Es la diferencia más preguntada. `orElse` recibe un **valor**; Java evalúa los argumentos antes de llamar al método, así que la expresión del valor por defecto se ejecuta **siempre**, aunque el `Optional` esté presente. `orElseGet` recibe un `Supplier`, una función que solo se llama si el `Optional` está vacío.

```java
static String expensiveDefault() {
  System.out.println("calculando");
  return "default";
}

Optional<String> present = Optional.of("x");

present.orElse(expensiveDefault());        // imprime "calculando" y descarta el resultado
present.orElseGet(() -> expensiveDefault()); // no imprime nada
```

Con una constante (`orElse("Invitado")`) da igual. Con algo costoso o con efectos (una consulta a la base de datos, una llamada HTTP, crear un registro), usa `orElseGet`: si no, haces el trabajo en todos los casos y, si tiene efectos, los provocas aunque no haga falta.

## Transformar sin abrir la caja

`Optional` tiene operaciones parecidas a las de `Stream`. Todas devuelven otro `Optional` y, si el original está vacío, no ejecutan la función: el vacío se propaga solo.

| Método         | Qué hace                                                                                          |
| -------------- | ------------------------------------------------------------------------------------------------- |
| `map(f)`       | Aplica `f` al valor. Si `f` devuelve `null`, el resultado es vacío.                               |
| `filter(p)`    | Deja el valor si cumple `p`; si no, queda vacío.                                                  |
| `flatMap(f)`   | Como `map`, pero `f` ya devuelve un `Optional`: evita terminar con `Optional<Optional<T>>`.       |
| `or(supplier)` | Si está vacío, usa **otro `Optional`** que da el supplier (Java 9). Sirve para encadenar fuentes. |
| `stream()`     | Un `Stream` de cero o un elemento (Java 9).                                                       |

```java
// Sin Optional: un chequeo de null por nivel
String city = null;
Order order = findOrder(orderId);
if (order != null && order.customer() != null && order.customer().address() != null) {
  city = order.customer().address().city();
}

// Con Optional, si cada método puede devolver "no hay":
// Optional<Customer> customer(), Optional<Address> address()
String cityOrDefault = findOrder(orderId)
    .flatMap(Order::customer)
    .flatMap(Customer::address)
    .map(Address::city)
    .orElse("Sin ciudad");
```

Regla práctica para elegir: si la función devuelve `T`, usa `map`; si devuelve `Optional<T>`, usa `flatMap`.

`or` sirve cuando el valor puede venir de varios lugares en orden de prioridad:

```java
Optional<String> locale = fromUserSettings()
    .or(() -> fromAcceptLanguageHeader())
    .or(() -> Optional.of("es-AR"));
```

## Dónde usarlo (y dónde no)

La documentación de `Optional` es clara: está pensado **principalmente como tipo de retorno** de métodos donde hace falta representar "no hay resultado" y donde devolver `null` probablemente cause errores.

- **Sí**: como retorno de búsquedas (`findById`, `findFirst`, `max`).
- **No como campo** de una clase. `Optional` no implementa `Serializable`, y cada instancia es un objeto extra en memoria. Guarda el campo como referencia que puede ser `null` y expón un getter que devuelva `Optional.ofNullable(campo)`.
- **No como parámetro**. Obliga a quien llama a envolver los argumentos, y el parámetro podría ser `null` igual. Es más claro tener dos métodos (sobrecarga) o aceptar `null` y documentarlo.
- **No para colecciones**. Una lista vacía ya representa "no hay elementos": devuelve `List.of()`, no `Optional<List<T>>` ni `null`.
- **Una variable `Optional` nunca debe ser `null`**: debe apuntar siempre a un `Optional`, vacío o presente. Devolver `null` desde un método que promete `Optional` rompe justamente la garantía que motivó usarlo.
- **No compares por identidad** (`==`) ni lo uses para sincronizar: es una clase _value-based_, la JVM puede reutilizar o crear instancias como le convenga. Compara con `equals`.
- **Para primitivos**, existen `OptionalInt`, `OptionalLong` y `OptionalDouble`, que evitan el _boxing_. Las devuelven, por ejemplo, `IntStream.max()` y `IntStream.average()`.

## En la entrevista

### ¿Para qué sirve `Optional` y qué problema resuelve?

Para que la firma de un método diga que el resultado puede faltar. Con `null`, la ausencia es invisible en el tipo y olvidarse de chequearla termina en un `NullPointerException`. Con `Optional<T>`, quien llama tiene que decidir qué hacer en el caso vacío (`orElse`, `orElseThrow`, `ifPresent`) antes de poder usar el valor.

### ¿Cuál es la diferencia entre `orElse` y `orElseGet`?

`orElse(valor)` recibe el valor ya calculado: la expresión se evalúa siempre, aunque el `Optional` esté presente. `orElseGet(supplier)` recibe una función que solo se ejecuta si está vacío. Con constantes da igual; con algo costoso o con efectos secundarios, `orElseGet` evita hacer ese trabajo cuando no hace falta.

### ¿Cuándo usas `map` y cuándo `flatMap`?

`map` cuando la función devuelve un valor común (`T`); `flatMap` cuando la función ya devuelve un `Optional<T>`. Si usaras `map` con una función que devuelve `Optional`, terminarías con un `Optional<Optional<T>>`.

### ¿Usarías `Optional` como campo de una entidad o como parámetro?

No. La documentación lo pensó como tipo de retorno. Como campo no es `Serializable` y agrega un objeto por instancia; como parámetro obliga a envolver argumentos y el parámetro igual podría ser `null`. Lo habitual es guardar la referencia que puede ser `null` y exponer un getter que devuelva `Optional.ofNullable(campo)`.
