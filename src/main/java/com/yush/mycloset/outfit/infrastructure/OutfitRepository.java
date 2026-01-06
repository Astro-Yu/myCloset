package com.yush.mycloset.outfit.infrastructure;

import com.yush.mycloset.outfit.domain.Outfit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OutfitRepository extends JpaRepository<Outfit, Long> {

    @Query("SELECT DISTINCT o FROM Outfit o " +
            "JOIN FETCH o.outfitItems oi ")
    List<Outfit> findAllWithOutfitItems();
}
