package com.lostfound.repository;

import com.lostfound.model.ItemLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemLogRepository extends JpaRepository<ItemLog, Long> {
    List<ItemLog> findByItemItemId(Long itemId);
}
