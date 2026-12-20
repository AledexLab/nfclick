package com.nfclick.tagscan.domain.repository;

import com.nfclick.tagscan.domain.model.TagScan;

import java.util.List;

///Repository — это объект, который предоставляет способ получать, сохранять, изменять и удалять данные.
///Долго думал почему такое название у этих пэкьэджей, теперь понял 🫡

public interface TagScanRepository {

    TagScan saveScan(TagScan tagScan, String idempotencyKey);
    List<TagScan> getAllScans();
}
