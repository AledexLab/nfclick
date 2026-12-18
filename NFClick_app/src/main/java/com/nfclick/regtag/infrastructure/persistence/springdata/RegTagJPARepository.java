package com.nfclick.regtag.infrastructure.persistence.springdata;

import com.nfclick.regtag.infrastructure.persistence.entity.RegTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface RegTagJPARepository
        extends JpaRepository<RegTagEntity, Long> {

    @Modifying
    @Transactional
    @Query("DELETE FROM RegTagEntity r WHERE r.tag_uid = :tag_uid")
    int deleteByTagUid(@Param("tag_uid") String tag_uid);

    @Query("SELECT COUNT(r) > 0 FROM RegTagEntity r WHERE r.tag_uid = :tag_uid")
    boolean existsByTagUid(@Param("tag_uid") String tag_uid);

}
