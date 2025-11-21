package com.akellosoftwares.nissmart_finance_api.repository;


import com.akellosoftwares.nissmart_finance_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByAccountNo(String accountNo);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.wallet WHERE u.id = :id")
    Optional<User> findUserWithWalletById(@Param("id") UUID id);


}
