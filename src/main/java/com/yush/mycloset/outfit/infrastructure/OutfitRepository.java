package com.yush.mycloset.outfit.infrastructure;

import com.yush.mycloset.outfit.domain.Outfit;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutfitRepository extends JpaRepository<Outfit, Long> {

    @Query("SELECT DISTINCT o FROM outfits o " +
            "JOIN FETCH o.outfitItems oi " +
            "WHERE o.userId = :userId")
    List<Outfit> findAllWithOutfitItems(@Param("userId") Long userId);

    @EntityGraph(attributePaths = "outfitItems")
    List<Outfit> findAllByOutfitItems_ItemId(Long itemId);

    @Query("SELECT o FROM outfits o LEFT JOIN FETCH o.outfitItems WHERE o.id = :id")
    Optional<Outfit> findByIdWithOutfitItems(@Param("id") Long id);

    Page<Outfit> findByUserId(Long userId, Pageable pageable);


}
