package com.lostfound.controller;

import com.lostfound.model.Item;
import com.lostfound.model.ItemStatus;
import com.lostfound.service.ItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    public ResponseEntity<Item> report(@RequestBody Item item, @RequestParam(required = false) Long reporterId) {
        Item created = itemService.reportItem(item, reporterId);
        return ResponseEntity.created(URI.create("/api/items/" + created.getItemId())).body(created);
    }

    @GetMapping
    public List<Item> all() {
        return itemService.getAllItems();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Item> getById(@PathVariable Long id) {
        return itemService.getById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Item> update(@PathVariable Long id, @RequestBody Item updates) {
        try {
            Item updated = itemService.updateItem(id, updates);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<Item> search(@RequestParam(required = false) String name,
                             @RequestParam(required = false) String category,
                             @RequestParam(required = false) String location) {
        if (name != null) return itemService.searchByName(name);
        if (category != null) return itemService.searchByCategory(category);
        if (location != null) return itemService.searchByLocation(location);
        return itemService.getAllItems();
    }

    @GetMapping("/status/{status}")
    public List<Item> byStatus(@PathVariable ItemStatus status) {
        return itemService.getByStatus(status);
    }
}
