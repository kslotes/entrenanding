package io.github.kslotes.entrenanding.exercises.directory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class UserDirectoryTest {

  private final User ana = new User("ana@example.com", "Ana García", "anita");
  private final User bruno = new User("bruno@example.com", "Bruno Díaz", null);
  private final User carla = new User("carla@example.com", "Carla Ruiz", "   ");

  private final UserDirectory directory = new UserDirectory(List.of(ana, bruno, carla));

  @Nested
  @DisplayName("findByEmail")
  class FindByEmail {

    @Test
    @DisplayName("encuentra un usuario existente")
    void findsExistingUser() {
      assertThat(directory.findByEmail("ana@example.com")).containsSame(ana);
    }

    @Test
    @DisplayName("ignora mayúsculas y espacios alrededor")
    void ignoresCaseAndSurroundingSpaces() {
      assertThat(directory.findByEmail("  ANA@Example.com ")).containsSame(ana);
    }

    @Test
    @DisplayName("devuelve un Optional vacío, nunca null, si no existe")
    void returnsEmptyWhenMissing() {
      assertThat(directory.findByEmail("nadie@example.com")).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("devuelve un Optional vacío si el email es null")
    void returnsEmptyForNullEmail() {
      assertThat(directory.findByEmail(null)).isNotNull().isEmpty();
    }
  }

  @Nested
  @DisplayName("displayName")
  class DisplayNameTests {

    @Test
    @DisplayName("usa el apodo si el usuario tiene uno")
    void prefersNickname() {
      assertThat(directory.displayName("ana@example.com")).isEqualTo("anita");
    }

    @Test
    @DisplayName("usa el nombre si el usuario no tiene apodo")
    void fallsBackToName() {
      assertThat(directory.displayName("bruno@example.com")).isEqualTo("Bruno Díaz");
    }

    @Test
    @DisplayName("usa el nombre si el apodo está en blanco")
    void ignoresBlankNickname() {
      assertThat(directory.displayName("carla@example.com")).isEqualTo("Carla Ruiz");
    }

    @Test
    @DisplayName("devuelve Invitado si el usuario no existe")
    void returnsGuestWhenMissing() {
      assertThat(directory.displayName("nadie@example.com")).isEqualTo("Invitado");
      assertThat(directory.displayName(null)).isEqualTo("Invitado");
    }
  }

  @Nested
  @DisplayName("require")
  class Require {

    @Test
    @DisplayName("devuelve el usuario si existe")
    void returnsExistingUser() {
      assertThat(directory.require("bruno@example.com")).isSameAs(bruno);
    }

    @Test
    @DisplayName("lanza IllegalArgumentException con el email si no existe")
    void throwsWhenMissing() {
      assertThatThrownBy(() -> directory.require("nadie@example.com"))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("nadie@example.com");
    }
  }
}
