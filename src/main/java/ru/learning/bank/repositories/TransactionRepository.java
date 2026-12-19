package ru.learning.bank.repositories;

import ru.learning.bank.entities.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Явные LEFT JOIN сохраняют пополнения/снятия с одной отсутствующей стороной.
    @Query(value = """
            SELECT t FROM BankTransaction AS t
            LEFT JOIN t.fromAccount AS fa
            LEFT JOIN fa.client AS fc
            LEFT JOIN t.toAccount AS ta
            LEFT JOIN ta.client AS tc
            WHERE fc.id = :clientId OR tc.id = :clientId
            ORDER BY t.createdAt DESC, t.id DESC
            """, countQuery = """
            SELECT COUNT(t) FROM BankTransaction AS t
            LEFT JOIN t.fromAccount AS fa
            LEFT JOIN fa.client AS fc
            LEFT JOIN t.toAccount AS ta
            LEFT JOIN ta.client AS tc
            WHERE fc.id = :clientId OR tc.id = :clientId
            """)
    Page<Transaction> findAllByClientId(@Param("clientId") Long clientId, Pageable pageable);

    Page<Transaction> findAllByFromAccount_IdOrToAccount_IdOrderByCreatedAtDescIdDesc(
            Long fromId, Long toId, Pageable pageable);
}
