package com.nfclick.regtag.application.service;

import com.nfclick.regtag.application.dto.RegTagRequest;
import com.nfclick.regtag.application.port.WalletLifecycle;
import com.nfclick.regtag.domain.exception.InvalidRegTagException;
import com.nfclick.regtag.domain.exception.RegTagNotFoundException;
import com.nfclick.regtag.domain.model.RegTag;
import com.nfclick.regtag.domain.repository.RegTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegTagService {

    private final RegTagRepository regTagRepository;
    private final WalletLifecycle walletLifecycle;

    public RegTagService(RegTagRepository regTagRepository, WalletLifecycle walletLifecycle) {
        this.regTagRepository = regTagRepository;
        this.walletLifecycle = walletLifecycle;
    }

    /** Регистрирует метку и сразу создаёт ей строку баланса (0 коинов). */
    @Transactional
    public RegTag saveRegTag(RegTagRequest regTagRequest) {
        RegTag regTag = new RegTag(
                regTagRequest.tag_uid(),
                regTagRequest.user_email(),
                regTagRequest.user_phone()
        );

        RegTag saved = regTagRepository.registerTag(regTag);
        walletLifecycle.registerTag(saved.getTagUid());
        return saved;
    }

    /** Удаляет метку и её баланс. История операций остаётся. */
    @Transactional
    public void deleteRegTag(String tag_uid) {
        if (tag_uid == null || tag_uid.isBlank()) {
            throw new InvalidRegTagException("tag_uid", "Empty tag_uid when deleting!");
        }

        Long deleted_count = regTagRepository.deleteByTagUid(tag_uid);

        if (deleted_count == null || deleted_count == 0) {
            throw new RegTagNotFoundException("tag_uid", "Tag didn't found!", tag_uid);
        }

        walletLifecycle.deleteTag(tag_uid);
    }

    @Transactional(readOnly = true)
    public List<RegTag> getRegTags() {
        return regTagRepository.getAllRegTags();
    }
}
