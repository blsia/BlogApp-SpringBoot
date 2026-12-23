package com.example.Blog.common.api;

import java.util.UUID;

/**
 * Port milik modul post yang diimplementasikan oleh adapter di modul post.
 * Ditempatkan di shared kernel agar modul category/tag tidak perlu bergantung
 * langsung pada modul post (mencegah siklus antar modul).
 */
public interface PostUsagePort {
    boolean existsByCategoryId(UUID categoryId);

    long countPublishedByCategoryId(UUID categoryId);

    boolean existsByTagId(UUID tagId);

    long countPublishedByTagId(UUID tagId);
}
