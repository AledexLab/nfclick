package com.nfclick.tagscan.application.service;

import com.nfclick.tagscan.domain.model.TagScan;
import com.nfclick.tagscan.domain.repository.TagScanRepository;
import com.nfclick.tagscan.application.dto.TagScanRequest;
import org.springframework.stereotype.Service;

import java.util.List;

///короче тут мы получаем данные о считывании методом registerScan
/// потом объект tagScan обрабатывает полученные данные
/// метод класса с интерфейсом repository выполняет save()
///
/// Это бизнес-логика сканирований

@Service
public class TagScanService {

    private final TagScanRepository tagScanrepository;

    public TagScanService(TagScanRepository repository) {
        this.tagScanrepository = repository;
    }

    public void registerScan(TagScanRequest request) {

        TagScan tagScan = new TagScan(
                request.tag_uid(),
                request.device_id()
        );

        tagScanrepository.saveScan(tagScan);
    }

    public List<TagScan> getScansList() {
        return tagScanrepository.getAllScans();
    }
}
