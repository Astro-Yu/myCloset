package com.yush.mycloset.outfit.infrastructure;

import com.yush.mycloset.outfit.domain.Outfit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutfitRepository extends JpaRepository<Outfit, Long> {
}
