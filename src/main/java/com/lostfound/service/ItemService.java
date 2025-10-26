package com.lostfound.service;

import com.lostfound.model.*;
import com.lostfound.repository.ItemLogRepository;
import com.lostfound.repository.ItemRepository;
import com.lostfound.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ItemService {
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final ItemLogRepository itemLogRepository;

    public ItemService(ItemRepository itemRepository, UserRepository userRepository, ItemLogRepository itemLogRepository) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.itemLogRepository = itemLogRepository;
    }

    @Transactional
    public Item reportItem(Item item, Long reporterId) {
        item.setReportedAt(LocalDateTime.now());
        item.setStatus(item.getStatus() == null ? ItemStatus.LOST : item.getStatus());
        if (reporterId != null) {
            userRepository.findById(reporterId).ifPresent(item::setReportedBy);
        }
    Item saved = itemRepository.save(item);
    ItemLog log = new ItemLog();
    log.setItem(saved);
    log.setAction("REPORTED");
    log.setPerformedBy(saved.getReportedBy());
    log.setTimestamp(LocalDateTime.now());
    log.setRemarks("Item reported");
        itemLogRepository.save(log);
        return saved;
    }

    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    public Optional<Item> getById(Long id) {
        return itemRepository.findById(id);
    }

    @Transactional
    public Item updateItem(Long id, Item updates) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Item not found"));
        if (updates.getName() != null) item.setName(updates.getName());
        if (updates.getCategory() != null) item.setCategory(updates.getCategory());
        if (updates.getDescription() != null) item.setDescription(updates.getDescription());
        if (updates.getLocation() != null) item.setLocation(updates.getLocation());
        if (updates.getRemarks() != null) item.setRemarks(updates.getRemarks());
        if (updates.getStatus() != null && updates.getStatus() != item.getStatus()) {
            // Validate transitions
            if (item.getStatus() == ItemStatus.RECOVERED) {
                throw new IllegalStateException("Cannot change status of a recovered item");
            }
            item.setStatus(updates.getStatus());
            if (updates.getStatus() == ItemStatus.RECOVERED) {
                item.setResolvedAt(LocalDateTime.now());
            }
            // log status change
        ItemLog log = new ItemLog();
        log.setItem(item);
        log.setAction("STATUS_CHANGED_TO_" + updates.getStatus());
        log.setTimestamp(LocalDateTime.now());
            itemLogRepository.save(log);
        }
        return itemRepository.save(item);
    }

    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }

    public List<Item> searchByName(String name) {
        return itemRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Item> searchByCategory(String category) {
        return itemRepository.findByCategoryIgnoreCase(category);
    }

    public List<Item> searchByLocation(String location) {
        return itemRepository.findByLocationContainingIgnoreCase(location);
    }

    public List<Item> getByStatus(ItemStatus status) {
        return itemRepository.findByStatus(status);
    }

    public List<Item> searchItems(String name, String category, String location, ItemStatus status) {
        List<Item> items = new ArrayList<>(itemRepository.findAll());
        if (name != null && !name.isBlank()) {
            items.removeIf(item -> item.getName() == null || !item.getName().toLowerCase().contains(name.toLowerCase()));
        }
        if (category != null && !category.isBlank()) {
            items.removeIf(item -> item.getCategory() == null || !item.getCategory().equalsIgnoreCase(category));
        }
        if (location != null && !location.isBlank()) {
            items.removeIf(item -> item.getLocation() == null || !item.getLocation().toLowerCase().contains(location.toLowerCase()));
        }
        if (status != null) {
            items.removeIf(item -> item.getStatus() != status);
        }
        return items;
    }
}
