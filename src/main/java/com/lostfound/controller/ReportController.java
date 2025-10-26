package com.lostfound.controller;

import com.lostfound.model.Item;
import com.lostfound.model.ItemStatus;
import com.lostfound.service.ItemService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ItemService itemService;

    public ReportController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping("/lost-items")
    public List<Item> lostItems() {
        return itemService.getByStatus(ItemStatus.LOST);
    }

    @GetMapping("/found-items")
    public List<Item> foundItems() {
        return itemService.getByStatus(ItemStatus.FOUND);
    }
}
