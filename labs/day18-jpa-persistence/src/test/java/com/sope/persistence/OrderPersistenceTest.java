package com.sope.persistence;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
class OrderPersistenceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void creatingOrderShouldGenerateId() {
        OrderEntity order = new OrderEntity(
                101L,
                new BigDecimal("1500.00"),
                OrderStatus.CREATED
        );

        entityManager.persistAndFlush(order);

        assertNotNull(order.getId());
    }

    @Test
    void loadingOrderTwiceShouldReturnSameManagedInstance() {
        OrderEntity order = new OrderEntity(
                101L,
                new BigDecimal("1500.00"),
                OrderStatus.CREATED
        );
        entityManager.persistAndFlush(order);
        entityManager.clear();

        OrderEntity firstReference = entityManager.find(OrderEntity.class, order.getId());
        OrderEntity secondReference = entityManager.find(OrderEntity.class, order.getId());

        assertSame(firstReference, secondReference);
    }

    @Test
    void managedEntityShouldPersistChangesWithoutSave() {
        OrderEntity order = new OrderEntity(
                101L,
                new BigDecimal("1500.00"),
                OrderStatus.CREATED
        );

        entityManager.persistAndFlush(order);
        Long id = order.getId();
        entityManager.clear();
        OrderEntity managed =
                entityManager.find(OrderEntity.class, id);
        managed.setTotalAmount(
                new BigDecimal("2500.00")
        );
        entityManager.flush();
        entityManager.clear();

        OrderEntity reloaded =
                entityManager.find(OrderEntity.class, id);

        assertEquals(
                0,
                new BigDecimal("2500.00")
                        .compareTo(reloaded.getTotalAmount())
        );
    }

    @Test
    void modifyingDetachedEntityShouldNotPersistChanges() {
        OrderEntity order = new OrderEntity(
                        101L,
                        new BigDecimal("1500.00"),
                        OrderStatus.CREATED
        );
        entityManager.persistAndFlush(order);
        Long id = order.getId();
        entityManager.clear();

        OrderEntity detached = entityManager.find(OrderEntity.class, id);
        entityManager.clear();
        detached.setTotalAmount(new BigDecimal("2500.00"));
        entityManager.flush();
        entityManager.clear();

        OrderEntity reloaded = entityManager.find(OrderEntity.class, id);

        assertEquals(
                        0,
                        new BigDecimal("1500.00")
                                .compareTo(reloaded.getTotalAmount())
        );
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void explicitFlushThenRollbackShouldRetainOriginalValue() {
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

        Long id = transactionTemplate.execute(status -> {
            OrderEntity order = new OrderEntity(
                            101L,
                            new BigDecimal("1500.00"),
                            OrderStatus.CREATED
            );
            entityManager.persist(order);
            entityManager.flush();
            return order.getId();
        });
        assertNotNull(id);

        try {
            assertThrows(IllegalStateException.class, () ->
                            transactionTemplate.executeWithoutResult(status -> {
                                OrderEntity managed = entityManager.find(OrderEntity.class, id);
                                managed.setTotalAmount(new BigDecimal("2500.00"));
                                entityManager.flush();
                                throw new IllegalStateException("Deliberately roll back transaction");
                            })
            );

            BigDecimal reloadedAmount = transactionTemplate.execute(
                            status -> entityManager.find(OrderEntity.class, id).getTotalAmount()
            );

            assertEquals(
                            0,
                            new BigDecimal("1500.00").compareTo(reloadedAmount)
            );
        } finally {
            transactionTemplate.executeWithoutResult(status ->
                            orderRepository.deleteById(id)
            );
        }
    }
} 