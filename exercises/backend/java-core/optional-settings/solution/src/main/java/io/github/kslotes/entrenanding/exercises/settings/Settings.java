package io.github.kslotes.entrenanding.exercises.settings;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Solución de referencia.
 *
 * <p>Cada método se arma encadenando operaciones de {@code Optional}: {@code or} para recorrer
 * fuentes en orden, {@code flatMap} para pasos que pueden fallar, {@code filter} para validar y
 * {@code orElse}/{@code orElseGet} para el valor por defecto. La trampa está en {@code secret}:
 * con {@code orElse(vault.get())} el vault se consultaría siempre, aunque el valor ya exista.
 */
public final class Settings {

  static final int DEFAULT_PORT = 8080;

  private final Map<String, String> overrides;
  private final Map<String, String> environment;

  public Settings(Map<String, String> overrides, Map<String, String> environment) {
    this.overrides = Map.copyOf(Objects.requireNonNull(overrides, "overrides"));
    this.environment = Map.copyOf(Objects.requireNonNull(environment, "environment"));
  }

  public Optional<String> get(String key) {
    // or() solo consulta la segunda fuente si la primera quedó vacía.
    return lookup(overrides, key).or(() -> lookup(environment, key));
  }

  public Optional<Integer> getInt(String key) {
    // flatMap porque parseInt ya devuelve Optional: un texto que no es número queda vacío.
    return get(key).flatMap(Settings::parseInt);
  }

  public int port() {
    return getInt("port").filter(p -> p >= 1 && p <= 65_535).orElse(DEFAULT_PORT);
  }

  public String secret(String key, Supplier<String> vault) {
    // orElseGet recibe el Supplier y solo lo llama si falta el valor.
    return get(key).orElseGet(vault);
  }

  private static Optional<String> lookup(Map<String, String> source, String key) {
    // Un valor en blanco cuenta como ausente; strip quita los espacios alrededor.
    return Optional.ofNullable(source.get(key)).map(String::strip).filter(v -> !v.isEmpty());
  }

  private static Optional<Integer> parseInt(String value) {
    try {
      return Optional.of(Integer.parseInt(value));
    } catch (NumberFormatException e) {
      return Optional.empty();
    }
  }
}
