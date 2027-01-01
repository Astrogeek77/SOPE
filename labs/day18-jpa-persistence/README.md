# Day 18: JPA Persistence Context and Transactions

This lab demonstrates how JPA manages entity identity and changes, and how
flushing differs from committing a transaction. The tests are in
`src/test/java/com/sope/persistence/OrderPersistenceTest.java`.

## Environment and dependencies

| Component | Version / configuration |
| --- | --- |
| Java compiler target | Java 17 (`java.version` in `pom.xml`) |
| Java runtime used for the verified test run | Java 25.0.5.1 |
| Maven Wrapper | Wrapper 3.3.4, Maven 3.9.12 |
| Spring Boot | 3.5.0 |
| Spring Data JPA / Hibernate | Supplied through the Spring Boot dependency management; Hibernate ORM resolved to 6.6.15.Final |
| H2 | Runtime dependency, resolved to 2.3.232 |
| Spring Boot Test / JUnit Jupiter | Test dependency, versions managed by Spring Boot |

The test slice uses an embedded H2 database. The lab configures Hibernate to
create and drop the schema for the test application context, and enables
formatted SQL logging in `src/main/resources/application.properties`.

## Behaviours tested

| Test | What it proves |
| --- | --- |
| Create an order | Persisting a new order and flushing it results in a non-null generated ID. |
| Load an order twice in one context | Two `find` calls for the same ID in the same persistence context return the exact same Java object (`assertSame`). |
| Modify a managed entity and flush | JPA dirty-checks the managed entity. After flushing and clearing the context, reloading the order returns the updated amount without calling `save`. |
| Modify a detached entity | Changing an entity after it has been detached does not update the database merely by calling `flush`; a reload still has the original amount. |
| Flush, then roll back | An update can be flushed to the database inside a transaction and still be rolled back. A fresh transaction sees the original amount. |

### Rollback test transaction boundaries

`@DataJpaTest` normally wraps each test in a transaction and rolls it back at
the end. The rollback test opts out of that test-managed transaction with
`Propagation.NOT_SUPPORTED`, then uses `TransactionTemplate` to:

1. Insert and commit the original order in one transaction.
2. Change the amount and flush in a separate transaction, then deliberately
   throw an exception so that transaction rolls back.
3. Read the amount in a new transaction and verify it remains unchanged.
4. Delete the test order in a cleanup transaction.

This setup makes the test verify a real rollback of the update rather than
mistaking the outer test transaction's final rollback for the behavior under
test.

## Run the tests

From the repository root, run the entire lab test suite:

```bash
bash ./mvnw -f labs/day18-jpa-persistence/pom.xml test
```

To run only the persistence test class:

```bash
bash ./mvnw -f labs/day18-jpa-persistence/pom.xml \
  -Dtest=OrderPersistenceTest test
```

The `bash` invocation works even when the wrapper script does not have its
executable bit set.

## Flush versus commit

**Flush** synchronizes pending changes in the persistence context with the
database by executing the necessary SQL statements. It can expose SQL or
constraint errors, but it does not finish the transaction. If the transaction
later rolls back, the flushed changes are rolled back too.

**Commit** successfully ends the transaction. Its changes become durable
according to the database's transaction guarantees and are visible to
subsequent transactions. In short, SQL execution may happen at flush, but
commit is what makes the transaction successful. JPA may also flush
automatically at certain points, such as before a query or transaction commit.

## Managed versus detached entities

A **managed** entity is associated with an active persistence context. JPA
tracks its state; when a managed entity is changed, dirty checking can generate
an `UPDATE` at flush without an explicit repository `save` call.

An entity becomes **detached** when it is removed from that context, for
example by `entityManager.clear()`. The detached Java object still exists, but
the persistence context no longer tracks its changes. Mutating it and calling
`flush` does not persist those changes. To save detached state, explicitly
merge it into a persistence context (and use the managed instance returned by
`merge`), or load and update a managed instance.
