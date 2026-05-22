package com.edulearn.auth.repository;

import com.edulearn.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findAllByRole(User.Role role);

    List<User> findByFullNameContainingIgnoreCase(String name);

    Optional<User> findByProviderAndProviderUserId(String provider, String providerUserId);

    Optional<User> findByResetToken(String resetToken);

    void deleteByUserId(Integer userId);
}