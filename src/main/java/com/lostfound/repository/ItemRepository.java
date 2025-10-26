package com.lostfound.repository;

import com.lostfound.model.Item;
import com.lostfound.model.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByNameContainingIgnoreCase(String name);
    List<Item> findByCategoryIgnoreCase(String category);
    List<Item> findByLocationContainingIgnoreCase(String location);
    List<Item> findByStatus(ItemStatus status);
}
