package com.example.Blog.category.api;

import com.example.Blog.category.api.dto.CategoryView;

import java.util.UUID;

/**
 * Kontrak publik modul category untuk dikonsumsi modul lain (mis. post).
 */
public interface CategoryLookup {
    CategoryView getCategory(UUID id);
}
