package com.shahaam.equipend.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shahaam.equipend.models.Settlement;

public interface SettlementsRepository extends JpaRepository<Settlement, UUID> {

    long countByGroup_GroupID(UUID groupID);

    List<Settlement> findByGroup_GroupID(UUID groupID);

    List<Settlement> findByPaidTo_UserID(UUID userID);

    List<Settlement> findByPaidBy_UserID(UUID userID);

    List<Settlement> findByGroup_GroupIDAndPaidTo_UserID(UUID groupID, UUID userID);

    List<Settlement> findByGroup_GroupIDAndPaidBy_UserID(UUID groupID, UUID userID);

    @Query(value = """
        SELECT COALESCE(SUM(amount), 0)
        FROM settlement
        WHERE group_id = :groupId
        AND paid_by = :paidBy
        AND paid_to = :paidTo
        """, nativeQuery = true)
    BigDecimal allRecordedSettlementBetween(@Param("groupId") UUID groupId,
                                            @Param("paidBy") UUID paidBy,
                                            @Param("paidTo") UUID paidTo);

    @Query(value = """
    SELECT
      COALESCE((
        SELECT SUM(es.share_amount)
        FROM expenses e
        JOIN expense_splits es ON es.expense_id = e.expense_id
        WHERE e.group_id = :groupId
          AND e.paid_by = :userId
          AND es.user_id <> :userId
      ), 0)
      -
      COALESCE((
        SELECT SUM(es.share_amount)
        FROM expenses e
        JOIN expense_splits es ON es.expense_id = e.expense_id
        WHERE e.group_id = :groupId
          AND e.paid_by <> :userId
          AND es.user_id = :userId
      ), 0)
      +
      COALESCE((
        SELECT SUM(s.amount) FROM settlement s
        WHERE s.group_id = :groupId AND s.paid_by = :userId
      ), 0)
      -
      COALESCE((
        SELECT SUM(s.amount) FROM settlement s
        WHERE s.group_id = :groupId AND s.paid_to = :userId
      ), 0)
    """, nativeQuery = true)
    BigDecimal netBalance(@Param("groupId") UUID groupId,
                        @Param("userId") UUID userId);


    @Query(value = """
        WITH movements AS (
            SELECT e.paid_by AS user_id, es.share_amount AS delta
            FROM expenses e
            JOIN expense_splits es ON es.expense_id = e.expense_id
            WHERE e.group_id = :groupId

            UNION ALL

            SELECT es.user_id, -es.share_amount
            FROM expenses e
            JOIN expense_splits es ON es.expense_id = e.expense_id
            WHERE e.group_id = :groupId

            UNION ALL

            SELECT s.paid_by, s.amount
            FROM settlement s
            WHERE s.group_id = :groupId

            UNION ALL

            SELECT s.paid_to, -s.amount
            FROM settlement s
            WHERE s.group_id = :groupId
        ),
        balances AS (
            SELECT user_id, SUM(delta) AS net
            FROM movements
            GROUP BY user_id
        )
        SELECT COALESCE(SUM(net), 0)
        FROM balances
        WHERE net > 0
        """, nativeQuery = true)
    BigDecimal pendingBalance(@Param("groupId") UUID groupId);
}
