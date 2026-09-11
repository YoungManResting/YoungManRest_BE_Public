package com.rest.server.domain.whatis.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import com.rest.server.domain.whatis.entity.WhatIsArticle;
import com.rest.server.domain.whatis.entity.WhatIsStatus;

public interface WhatIsArticleRepository extends JpaRepository<WhatIsArticle, Long> {
    List<WhatIsArticle> findAllByDeletedAtIsNullOrderByCreatedAtDesc();
    List<WhatIsArticle> findAllByStatusAndDeletedAtIsNullOrderByPublishedAtDesc(WhatIsStatus status);
    List<WhatIsArticle> findAllByStatusAndDeletedAtIsNullOrderByGenerationStartedAtAsc(WhatIsStatus status);
    Optional<WhatIsArticle> findBySlugAndStatusAndDeletedAtIsNull(String slug, WhatIsStatus status);
    boolean existsBySlug(String slug);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from WhatIsArticle a where a.id = :id and a.deletedAt is null")
    Optional<WhatIsArticle> findForUpdate(@Param("id") Long id);
}
