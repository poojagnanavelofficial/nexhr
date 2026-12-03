package com.nexhr.repository;

import com.nexhr.entity.Account;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface Accounts extends JpaRepository<Account,Long> {
    Optional<Account> findByEmail(String email);
    Optional<Account> findByEmployeeId(Long id);
    @Modifying(clearAutomatically=true, flushAutomatically=true) @Query("update Account a set a.sessionVersion=a.sessionVersion+1 where a.id=:id")
    int revoke(@Param("id") Long id);
}
