package com.lostfound.controller;

import com.lostfound.model.ItemLog;
import com.lostfound.service.ItemLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/item-logs")
public class ItemLogController {
    private final ItemLogService itemLogService;

    public ItemLogController(ItemLogService itemLogService) {
        this.itemLogService = itemLogService;
    }

    @PostMapping
    public ResponseEntity<ItemLog> add(@RequestBody ItemLog log) {
        ItemLog saved = itemLogService.addLog(log);
        return ResponseEntity.created(URI.create("/api/item-logs/" + saved.getLogId())).body(saved);
    }

    @GetMapping("/item/{id}")
    public List<ItemLog> byItem(@PathVariable Long id) {
        return itemLogService.getLogsForItem(id);
    }
}
