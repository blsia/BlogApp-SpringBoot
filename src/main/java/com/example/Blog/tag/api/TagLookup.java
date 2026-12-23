package com.example.Blog.tag.api;

import com.example.Blog.tag.api.dto.TagView;

import java.util.Set;
import java.util.UUID;

/**
 * Kontrak publik modul tag untuk dikonsumsi modul lain (mis. post).
 */
public interface TagLookup {
    TagView getTag(UUID id);

    Set<TagView> getTagsByIds(Set<UUID> ids);
}
