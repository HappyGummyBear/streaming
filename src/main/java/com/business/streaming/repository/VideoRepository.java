package com.business.streaming.repository;

import com.business.streaming.entity.Video;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoRepository extends JpaRepository<Video, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Video v where v.id = :id")
    Optional<Video> findForUploadConfirmation(@Param("id") UUID id);

    @Query("""
            select v.id from Video v
            where v.status in ('UPLOADED', 'PROCESSING')
            order by v.createdAt
            """)
    List<UUID> findVideosAwaitingEncoding();
}
