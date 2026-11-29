package io.github.kslotes.entrenanding.exercises.settings;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * La configuración de una aplicación, resuelta desde varias fuentes en orden de prioridad.
 *
 * <p>Lee {@code statement.md} en la carpeta del ejercicio y haz que pasen los tests de
 * {@code SettingsTest}.
 */
public final class Settings {

  public Settings(Map<String, String> overrides, Map<String, String> environment) {
    throw new UnsupportedOperationException("TODO");
  }

  public Optional<String> get(String key) {
    throw new UnsupportedOperationException("TODO");
  }

  public Optional<Integer> getInt(String key) {
    throw new UnsupportedOperationException("TODO");
  }

  public int port() {
    throw new UnsupportedOperationException("TODO");
  }

  public String secret(String key, Supplier<String> vault) {
    throw new UnsupportedOperationException("TODO");
  }
}
