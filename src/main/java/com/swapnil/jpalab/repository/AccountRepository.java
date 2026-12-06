package com.swapnil.jpalab.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.swapnil.jpalab.model.AccountEntity;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    Optional<AccountEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<AccountEntity> findByActiveTrueAndBalancePaiseGreaterThanEqualOrderByBalancePaiseDesc(long minBalancePaise);

    List<AccountEntity> findByHolderNameContainingIgnoreCase(String holderName);

    @Query("""
        SELECT a 
        FROM AccountEntity a
        WHERE (:active IS NULL OR a.active = :active)
        AND (:minBalancePaise IS NULL OR a.balancePaise >= :minBalancePaise)
        ORDER BY a.balancePaise DESC, a.id ASC
        """) 
    List<AccountEntity> searchAccounts(
        @Param("active") Boolean active,
        @Param("minBalancePaise") Long minBalancePaise);

    @Query(value = """
        SELECT COALESCE(SUM(balance_paise),0)
        FROM accounts
        WHERE active = :active
    """,nativeQuery = true)
    long sumBalancePaiseByActiveNative(@Param("active") boolean active);

    @Query("SELECT DISTINCT a FROM AccountEntity a LEFT JOIN FETCH a.transactions ORDER BY a.id asc")
    List<AccountEntity> findAllWithTransactions();
}
