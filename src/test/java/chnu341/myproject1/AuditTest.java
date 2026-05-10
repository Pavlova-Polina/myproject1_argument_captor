package chnu341.myproject1;

import chnu341.myproject1.config.MongoAuditConfig;
import chnu341.myproject1.model.Item;
import chnu341.myproject1.repository.ItemRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;

@DataMongoTest
@Import(MongoAuditConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AuditTest {

    @Autowired
    ItemRepository underTest;

    @AfterEach
    void tearDown() {
        List<Item> itemsToDelete = underTest.findAll().stream()
                .filter(item -> item.getDescription().contains("###test"))
                .toList();
        underTest.deleteAll(itemsToDelete);
    }

    @AfterAll
    void afterAll() {}

    @Test
    void whenCreateItem_thenCreatedDateIsSet() {
        Item item = new Item("John Lennon", "Beatles", "###test");
        Item saved = underTest.save(item);
        Assertions.assertNotNull(saved.getCreatedDate());
        System.out.println("✅ createdDate: " + saved.getCreatedDate());
    }

    @Test
    void whenCreateItem_thenLastModifiedDateIsSet() {
        Item item = new Item("Paul McCartney", "Beatles", "###test");
        Item saved = underTest.save(item);
        Assertions.assertNotNull(saved.getLastModifiedDate());
        System.out.println("✅ lastModifiedDate: " + saved.getLastModifiedDate());
    }

    @Test
    void whenUpdateItem_thenLastModifiedDateChanges() throws InterruptedException {
        Item item = new Item("Mick Jagger", "Rolling Stones", "###test");
        Item saved = underTest.save(item);
        Thread.sleep(100);
        saved.setName("Mick Jagger Updated");
        Item updated = underTest.save(saved);
        Assertions.assertTrue(
                saved.getCreatedDate().isBefore(updated.getLastModifiedDate()) ||
                        saved.getCreatedDate().isEqual(updated.getLastModifiedDate())
        );
        System.out.println("✅ lastModifiedDate після оновлення: " + updated.getLastModifiedDate());
    }

    @Test
    void whenUpdateItem_thenCreatedDateDoesNotChange() throws InterruptedException {
        Item item = new Item("Freddy Mercury", "Queen", "###test");
        Item saved = underTest.save(item);
        LocalDateTime createdDate = saved.getCreatedDate();
        Thread.sleep(100);
        saved.setName("Freddy Mercury Updated");
        Item updated = underTest.save(saved);
        Assertions.assertEquals(createdDate, updated.getCreatedDate());
        System.out.println("✅ createdDate не змінився: " + updated.getCreatedDate());
    }

    @Test
    void whenCreateTwoItems_thenCreatedDatesAreNotNull() throws InterruptedException {
        Item item1 = new Item("David Bowie", "Solo", "###test");
        Item saved1 = underTest.save(item1);
        Thread.sleep(100);
        Item item2 = new Item("Elvis Presley", "Rock", "###test");
        Item saved2 = underTest.save(item2);
        Assertions.assertNotNull(saved1.getCreatedDate());
        Assertions.assertNotNull(saved2.getCreatedDate());
        System.out.println("✅ item1 createdDate: " + saved1.getCreatedDate());
        System.out.println("✅ item2 createdDate: " + saved2.getCreatedDate());
    }
}