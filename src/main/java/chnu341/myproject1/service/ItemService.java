package chnu341.myproject1.service;

import chnu341.myproject1.model.Item;
import chnu341.myproject1.repository.ItemRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import chnu341.myproject1.request.ItemCreateRequest;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    private List<Item> items = new ArrayList<>();
    {
        items.add(new Item("1", "name1", "000001", "description1"));
        items.add(new Item("2", "name2", "000002", "description2"));
        items.add(new Item("3", "name3", "000003", "description3"));
    }

@PostConstruct
    void init() {
        itemRepository.deleteAll();
        itemRepository.saveAll(items);
    }

    public List<Item> getAll() {return itemRepository.findAll();}
    public Item getById(String id) { return itemRepository.findById(id).orElse(null);}
    public Item update(Item item) {
        if (item.getId() == null) {
            return null;
        }
        return itemRepository.save(item);
    }
    public void delById(String id) {itemRepository.deleteById(id);}


    public Item create(Item item) {
        if (itemRepository.existsById(item.getId() != null ? item.getId() : "")) {
            return null;
        }
        return itemRepository.save(item);
    }
    public Item createByRequest(ItemCreateRequest request) {
        Item item = new Item(request.name(), request.code(), request.description());
        return itemRepository.save(item);
    }
}