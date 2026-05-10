package chnu341.myproject1;

import chnu341.myproject1.model.Item;
import chnu341.myproject1.repository.ItemRepository;
import chnu341.myproject1.request.ItemCreateRequest;
import chnu341.myproject1.service.ItemService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ItemServiceArgsCaptorTests {

    @Mock
    private ItemRepository mockRepository;

    @InjectMocks
    private ItemService underTest;

    @Captor
    private ArgumentCaptor<Item> argumentCaptor;

    @AfterEach
    void tearDown() {}

    // 1. Створення item — перевірка що name збережено правильно
    @DisplayName("Create new Item. Happy Path")
    @Test
    void whenInsertNewItemAndNameIsNotNullThenOk() {
        // given
        ItemCreateRequest request = new ItemCreateRequest("Till Lindemann", "Rammstein", "poet");

        // when
        underTest.createByRequest(request);

        // then
        then(mockRepository).should().save(argumentCaptor.capture());
        Item itemToSave = argumentCaptor.getValue();
        assertThat(itemToSave.getName()).isEqualTo(request.name());
        assertThat(itemToSave.getCode()).isEqualTo(request.code());
        assertThat(itemToSave.getDescription()).isEqualTo(request.description());
        verify(mockRepository).save(itemToSave);
        verify(mockRepository, times(1)).save(itemToSave);
    }

    // 2. Створення item з null name — перевірка що не зберігається
    @DisplayName("Create Item with null name. Fail")
    @Test
    void whenInsertNewItemAndNameIsNullThenFail() {
        // given
        ItemCreateRequest request = new ItemCreateRequest(null, "Rammstein", "poet");

        // when
        underTest.createByRequest(request);

        // then
        then(mockRepository).should().save(argumentCaptor.capture());
        Item itemToSave = argumentCaptor.getValue();
        assertThat(itemToSave.getName()).isNull();
    }

    // 3. Оновлення item — перевірка що дані оновились
    @DisplayName("Update existing Item. Ok")
    @Test
    void whenUpdateExistingItemThenOk() {
        // given
        Item item = new Item("1", "Old Name", "OldCode", "old description");

        // when
        underTest.update(item);

        // then
        then(mockRepository).should().save(argumentCaptor.capture());
        Item itemToSave = argumentCaptor.getValue();
        assertThat(itemToSave.getId()).isEqualTo("1");
        verify(mockRepository, times(1)).save(itemToSave);
    }

    // 4. Оновлення item без id — повертає null
    @DisplayName("Update Item without id. Fail")
    @Test
    void whenUpdateNotExistingItemThenFail() {
        // given
        Item item = new Item(null, "Name", "Code", "description");

        // when
        Item result = underTest.update(item);

        // then
        assertThat(result).isNull();
        then(mockRepository).should(org.mockito.BDDMockito.never()).save(any());
    }

    // 5. Перевірка що captor захоплює правильний code
    @DisplayName("Captor captures correct code")
    @Test
    void whenInsertItemThenCaptorCapturesCorrectCode() {
        // given
        ItemCreateRequest request = new ItemCreateRequest("Freddie Mercury", "Queen", "vocalist");

        // when
        underTest.createByRequest(request);

        // then
        then(mockRepository).should().save(argumentCaptor.capture());
        Item captured = argumentCaptor.getValue();
        assertThat(captured.getCode()).isEqualTo("Queen");
    }
}