package com.example.cms.repo;

import com.example.cms.model.CmsPage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CmsPageRepository extends JpaRepository<CmsPage, Long> {
    Optional<CmsPage> findBySlug(String slug);
    Optional<CmsPage> findBySlugAndStatus(String slug, CmsPage.Status status);
    List<CmsPage> findByStatusOrderByUpdatedAtDesc(CmsPage.Status status);
    List<CmsPage> findAllByOrderByUpdatedAtDesc();
    long countByStatus(CmsPage.Status status);
}
