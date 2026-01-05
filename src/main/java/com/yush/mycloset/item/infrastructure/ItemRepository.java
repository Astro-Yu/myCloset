package com.yush.mycloset.item.infrastructure;

import com.yush.mycloset.item.domain.Category;
import com.yush.mycloset.item.domain.Item;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findAllByCategory(Category category);
}
