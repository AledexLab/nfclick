package com.nfclick.regtag.infrastructure.persistence.springdata;

import com.nfclick.regtag.infrastructure.persistence.entity.TagBalanceEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface TagBalanceJPARepository
        extends JpaRepository<TagBalanceEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM TagBalanceEntity b WHERE b.tag_uid = :tag_uid")
    Optional<TagBalanceEntity> findByTagUidForUpdate(@Param("tag_uid") String tag_uid);

    @Query("SELECT b FROM TagBalanceEntity b WHERE b.tag_uid = :tag_uid")
    Optional<TagBalanceEntity> findByTagUid(@Param("tag_uid") String tag_uid);

    @Modifying
    @Transactional
    @Query("DELETE FROM TagBalanceEntity b WHERE b.tag_uid = :tag_uid")
    int deleteByTagUid(@Param("tag_uid") String tag_uid);
}
