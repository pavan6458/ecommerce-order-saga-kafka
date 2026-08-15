package com.ecommerce.orders.repository;

import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.domain.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistence gateway for the Order aggregate.
 *
 * <p>There is deliberately no {@code OrderItemRepository}: {@code order_items} rows belong to
 * their parent order and are written through the {@code CascadeType.ALL} / {@code orphanRemoval}
 * association on {@link Order}. Reaching them independently would let callers bypass the
 * {@code total_amount} invariant that {@link Order#addItem} maintains.
 *
 * <p>Spring Boot finds this interface because it sits under the application's own package; no
 * {@code @EnableJpaRepositories} is required.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    /**
     * Loads an order together with its items in one query, avoiding a lazy-load on the
     * {@code items} collection after the transaction closes.
     */
    @EntityGraph(attributePaths = "items")
    Optional<Order> findWithItemsById(UUID id);

    Optional<Order> findByOrderNumber(String orderNumber);

    @EntityGraph(attributePaths = "items")
    Optional<Order> findWithItemsByOrderNumber(String orderNumber);

    boolean existsByOrderNumber(String orderNumber);

    /**
     * Primary lookup for saga reply handlers, which carry the correlation id rather than the
     * order id.
     */
    @EntityGraph(attributePaths = "items")
    Optional<Order> findWithItemsByCorrelationId(UUID correlationId);

    Optional<Order> findByCorrelationId(UUID correlationId);

    Page<Order> findByCustomerIdOrderByCreatedAtDesc(UUID customerId, Pageable pageable);

    Page<Order> findByCustomerIdAndStatus(UUID customerId, OrderStatus status, Pageable pageable);

    /**
     * Orders that entered a waiting state and never heard back — the input to a saga timeout
     * sweep that compensates or fails them.
     *
     * @param statuses the {@code *_PENDING} states to sweep
     * @param olderThan cutoff for {@code updated_at}
     */
    List<Order> findByStatusInAndUpdatedAtBefore(Collection<OrderStatus> statuses, Instant olderThan);

    long countByStatus(OrderStatus status);
}
