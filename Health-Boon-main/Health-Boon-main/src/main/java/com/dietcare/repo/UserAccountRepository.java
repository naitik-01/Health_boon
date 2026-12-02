package com.dietcare.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dietcare.domain.Role;
import com.dietcare.domain.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByPublicId(String publicId);

    boolean existsByPublicId(String publicId);

    List<UserAccount> findByDoctorAndRoleOrderByNameAsc(UserAccount doctor, Role role);
}
