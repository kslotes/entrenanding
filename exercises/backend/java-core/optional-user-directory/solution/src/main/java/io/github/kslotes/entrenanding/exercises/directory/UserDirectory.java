package io.github.kslotes.entrenanding.exercises.directory;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Solución de referencia.
 *
 * <p>La idea central es que ningún método público devuelve {@code null}: la ausencia vive en el
 * tipo ({@code Optional<User>}) y cada método decide qué hacer con ella usando las operaciones de
 * {@code Optional} en lugar de {@code if (x != null)}.
 */
public final class UserDirectory {

  static final String GUEST = "Invitado";

  private final Map<String, User> usersByEmail;

  public UserDirectory(Collection<User> users) {
    // La clave normalizada permite buscar sin distinguir mayúsculas ni espacios alrededor.
    this.usersByEmail =
        users.stream().collect(Collectors.toUnmodifiableMap(u -> normalize(u.email()), Function.identity()));
  }

  public Optional<User> findByEmail(String email) {
    // ofNullable cubre un email null; Map.get devuelve null si no existe, y map lo vuelve vacío.
    return Optional.ofNullable(email).map(UserDirectory::normalize).map(usersByEmail::get);
  }

  public String displayName(String email) {
    // flatMap porque nickname() ya devuelve Optional: con map quedaría Optional<Optional<String>>.
    // or() prueba la siguiente fuente solo si la anterior quedó vacía.
    return findByEmail(email)
        .flatMap(user -> user.nickname().filter(nick -> !nick.isBlank()).or(() -> Optional.of(user.name())))
        .orElse(GUEST);
  }

  public User require(String email) {
    // orElseThrow recibe un Supplier: la excepción solo se crea si falta el usuario.
    return findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("No existe el usuario: " + email));
  }

  private static String normalize(String email) {
    return email.strip().toLowerCase(Locale.ROOT);
  }
}
