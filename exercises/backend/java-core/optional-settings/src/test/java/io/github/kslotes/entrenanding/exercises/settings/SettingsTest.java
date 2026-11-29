package io.github.kslotes.entrenanding.exercises.settings;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SettingsTest {

  private static Settings settings(Map<String, String> overrides, Map<String, String> environment) {
    return new Settings(overrides, environment);
  }

  @Nested
  @DisplayName("get")
  class Get {

    @Test
    @DisplayName("prefiere el override sobre la variable de entorno")
    void prefersOverride() {
      var s = settings(Map.of("db.url", "jdbc:override"), Map.of("db.url", "jdbc:env"));
      assertThat(s.get("db.url")).contains("jdbc:override");
    }

    @Test
    @DisplayName("usa la variable de entorno si no hay override")
    void fallsBackToEnvironment() {
      var s = settings(Map.of(), Map.of("db.url", "jdbc:env"));
      assertThat(s.get("db.url")).contains("jdbc:env");
    }

    @Test
    @DisplayName("quita los espacios alrededor del valor")
    void stripsValues() {
      var s = settings(Map.of("name", "  shop  "), Map.of());
      assertThat(s.get("name")).contains("shop");
    }

    @Test
    @DisplayName("un override en blanco cuenta como ausente")
    void blankOverrideIsAbsent() {
      var s = settings(Map.of("db.url", "   "), Map.of("db.url", "jdbc:env"));
      assertThat(s.get("db.url")).contains("jdbc:env");
    }

    @Test
    @DisplayName("devuelve un Optional vacío, nunca null, si no está en ninguna fuente")
    void returnsEmptyWhenMissing() {
      assertThat(settings(Map.of(), Map.of()).get("db.url")).isNotNull().isEmpty();
    }
  }

  @Nested
  @DisplayName("getInt")
  class GetInt {

    @Test
    @DisplayName("convierte el valor a entero")
    void parsesInteger() {
      assertThat(settings(Map.of("workers", " 4 "), Map.of()).getInt("workers")).contains(4);
    }

    @Test
    @DisplayName("devuelve vacío si el valor no es un número")
    void returnsEmptyForInvalidNumber() {
      assertThat(settings(Map.of("workers", "four"), Map.of()).getInt("workers")).isEmpty();
    }

    @Test
    @DisplayName("devuelve vacío si la clave no existe")
    void returnsEmptyWhenMissing() {
      assertThat(settings(Map.of(), Map.of()).getInt("workers")).isNotNull().isEmpty();
    }
  }

  @Nested
  @DisplayName("port")
  class Port {

    @Test
    @DisplayName("usa el puerto configurado")
    void usesConfiguredPort() {
      assertThat(settings(Map.of(), Map.of("port", "9090")).port()).isEqualTo(9090);
    }

    @Test
    @DisplayName("usa 8080 si no está configurado")
    void defaultsTo8080() {
      assertThat(settings(Map.of(), Map.of()).port()).isEqualTo(8080);
    }

    @Test
    @DisplayName("usa 8080 si el valor no es un número")
    void defaultsWhenInvalid() {
      assertThat(settings(Map.of("port", "http"), Map.of()).port()).isEqualTo(8080);
    }

    @Test
    @DisplayName("usa 8080 si el puerto está fuera de rango")
    void defaultsWhenOutOfRange() {
      assertThat(settings(Map.of("port", "0"), Map.of()).port()).isEqualTo(8080);
      assertThat(settings(Map.of("port", "70000"), Map.of()).port()).isEqualTo(8080);
      assertThat(settings(Map.of("port", "65535"), Map.of()).port()).isEqualTo(65535);
    }
  }

  @Nested
  @DisplayName("secret")
  class Secret {

    @Test
    @DisplayName("no consulta el vault si el valor está configurado")
    void doesNotCallVaultWhenPresent() {
      var calls = new AtomicInteger();
      Supplier<String> vault =
          () -> {
            calls.incrementAndGet();
            return "from-vault";
          };

      var s = settings(Map.of(), Map.of("api.key", "from-env"));

      assertThat(s.secret("api.key", vault)).isEqualTo("from-env");
      assertThat(calls).hasValue(0);
    }

    @Test
    @DisplayName("consulta el vault una sola vez si el valor falta")
    void callsVaultOnceWhenMissing() {
      var calls = new AtomicInteger();
      Supplier<String> vault =
          () -> {
            calls.incrementAndGet();
            return "from-vault";
          };

      assertThat(settings(Map.of(), Map.of()).secret("api.key", vault)).isEqualTo("from-vault");
      assertThat(calls).hasValue(1);
    }
  }
}
