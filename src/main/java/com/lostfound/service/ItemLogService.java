package com.lostfound.service;

import com.lostfound.model.ItemLog;
import com.lostfound.repository.ItemLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ItemLogService {
    private final ItemLogRepository itemLogRepository;

    public ItemLogService(ItemLogRepository itemLogRepository) {
        this.itemLogRepository = itemLogRepository;
    }

    public ItemLog addLog(ItemLog log) {
        if (log.getTimestamp() == null) log.setTimestamp(LocalDateTime.now());
        return itemLogRepository.save(log);
    }

    public List<ItemLog> getLogsForItem(Long itemId) {
        return itemLogRepository.findByItemItemId(itemId);
    }
}
