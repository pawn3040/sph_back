package com.pawansf.sph.repo;

import com.pawansf.sph.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByCategory(String category);

    boolean existsByNameAndSizeDescription(String name, String sizeDescription);
}
