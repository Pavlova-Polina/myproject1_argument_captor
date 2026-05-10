package chnu341.myproject1;

import chnu341.myproject1.model.Item;
import chnu341.myproject1.repository.ItemRepository;
import chnu341.myproject1.service.ItemService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceMockTests {

    @Mock
    ItemRepository mockRepository;

    @InjectMocks
    ItemService underTest;

    @AfterEach
    void tearDown() {}

    // 1. Створення item — happy path
    @Test
    @DisplayName("Create new Item. Happy Path")
    void whenInsertNewItemThenOk() {
        // given
        Item item = new Item(null, "John Lennon", "Beatles", "description");
        when(mockRepository.existsById(any())).thenReturn(false);
        when(mockRepository.save(item)).thenReturn(item);

        // when
        Item result = underTest.create(item);

        // then
        verify(mockRepository).save(item);
        Assertions.assertNotNull(result);
    }

    // 2. Створення item який вже існує — повертає null
    @Test
    @DisplayName("Create existing Item. Returns null")
    void whenInsertExistingItemThenNull() {
        // given
        Item item = new Item("1", "John Lennon", "Beatles", "description");
        when(mockRepository.existsById("1")).thenReturn(true);

        // when
        Item result = underTest.create(item);

        // then
        verify(mockRepository, never()).save(any());
        Assertions.assertNull(result);
    }

    // 3. Отримати всі items
    @Test
    @DisplayName("Get all items")
    void whenGetAllThenReturnList() {
        // given
        List<Item> items = List.of(
                new Item("1", "John Lennon", "Beatles", "description"),
                new Item("2", "Paul McCartney", "Beatles", "description")
        );
        when(mockRepository.findAll()).thenReturn(items);

        // when
        List<Item> result = underTest.getAll();

        // then
        verify(mockRepository).findAll();
        assertThat(result).hasSize(2);
    }

    // 4. Отримати item по id
    @Test
    @DisplayName("Get item by id")
    void whenGetByIdThenReturnItem() {
        // given
        Item item = new Item("1", "John Lennon", "Beatles", "description");
        when(mockRepository.findById("1")).thenReturn(Optional.of(item));

        // when
        Item result = underTest.getById("1");

        // then
        verify(mockRepository).findById("1");
        Assertions.assertNotNull(result);
        Assertions.assertEquals("John Lennon", result.getName());
    }

    // 5. Видалити item
    @Test
    @DisplayName("Delete item by id")
    void whenDeleteThenRepositoryDeleteCalled() {
        // given
        String id = "1";
        doNothing().when(mockRepository).deleteById(id);

        // when
        underTest.delById(id);

        // then
        verify(mockRepository, times(1)).deleteById(id);
    }
}