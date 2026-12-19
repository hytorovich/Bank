package ru.learning.bank.repositories;

import ru.learning.bank.entities.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findAllByClient_IdOrderById(Long clientId);

    Optional<Account> findByIdAndClient_Id(Long id, Long clientId);

    boolean existsByClient_Id(Long clientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findLockedById(Long id);
}
