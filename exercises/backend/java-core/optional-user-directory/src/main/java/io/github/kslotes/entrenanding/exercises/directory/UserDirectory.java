package io.github.kslotes.entrenanding.exercises.directory;

import java.util.Collection;
import java.util.Optional;

/**
 * Un directorio de usuarios que se buscan por email.
 *
 * <p>Lee {@code statement.md} en la carpeta del ejercicio y haz que pasen los tests de
 * {@code UserDirectoryTest}.
 */
public final class UserDirectory {

  public UserDirectory(Collection<User> users) {
    throw new UnsupportedOperationException("TODO");
  }

  public Optional<User> findByEmail(String email) {
    throw new UnsupportedOperationException("TODO");
  }

  public String displayName(String email) {
    throw new UnsupportedOperationException("TODO");
  }

  public User require(String email) {
    throw new UnsupportedOperationException("TODO");
  }
}
