package io.github.kslotes.entrenanding.exercises.directory;

import java.util.Objects;
import java.util.Optional;

/**
 * Un usuario del directorio. Esta clase ya está completa: no hace falta editarla.
 *
 * <p>El apodo es opcional. Se guarda como una referencia que puede ser {@code null} y se expone
 * con un getter que devuelve {@link Optional}, en lugar de usar {@code Optional} como campo.
 */
public final class User {

  private final String email;
  private final String name;
  private final String nickname;

  public User(String email, String name, String nickname) {
    this.email = Objects.requireNonNull(email, "email");
    this.name = Objects.requireNonNull(name, "name");
    this.nickname = nickname;
  }

  public String email() {
    return email;
  }

  public String name() {
    return name;
  }

  /** El apodo, o un {@code Optional} vacío si el usuario no tiene. */
  public Optional<String> nickname() {
    return Optional.ofNullable(nickname);
  }
}
