package com.bussineshub.erp.repository;

import com.bussineshub.erp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones de base de datos con Usuario
 *
 * JpaRepository<User, Long> proporciona automáticamente:
 * - save(user)
 * - findById(id)
 * - findAll()
 * - deleteById(id)
 * - count()
 * - existsById(id)
 * Y muchos más...
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Busca un usuario por su username
     * Spring Data JPA crea la query automáticamente basándose en el nombre del método
     */
    Optional<User> findByUsername(String username);

    /**
     * Busca un usuario por su email
     */
    Optional<User> findByEmail(String email);

    /**
     * Verifica si existe un usuario con ese username
     */
    boolean existsByUsername(String username);

    /**
     * Verifica si existe un usuario con ese email
     */
    boolean existsByEmail(String email);

    /**
     * Busca usuarios por rol
     */
    List<User> findByRole(User.Role role);

    /**
     * Busca usuarios activos
     */
    List<User> findByActiveTrue();

    /**
     * Busca usuarios por nombre completo (ignora mayúsculas/minúsculas)
     */
    List<User> findByFullNameContainingIgnoreCase(String fullName);

    /**
     * Query personalizada con JPQL
     * Busca usuarios activos con un rol específico
     */
    @Query("SELECT u FROM User u WHERE u.active = true AND u.role = :role")
    List<User> findActiveUsersByRole(User.Role role);

    /**
     * Cuenta usuarios por rol
     */
    long countByRole(User.Role role);
}