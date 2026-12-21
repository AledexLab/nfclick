package com.nfclick.regtag.application.service;

import com.nfclick.regtag.application.dto.RegTagRequest;
import com.nfclick.regtag.application.port.WalletLifecycle;
import com.nfclick.regtag.domain.model.RegTag;
import com.nfclick.regtag.domain.repository.RegTagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegTagServiceTest {

    @Mock
    private RegTagRepository regTagRepository;
    @Mock
    private WalletLifecycle walletLifecycle;
    @InjectMocks
    private RegTagService regTagService;

    @Test
    void registrationRequestsWalletProvisioningThroughPort() {
        when(regTagRepository.registerTag(any())).thenAnswer(invocation -> invocation.getArgument(0));

        RegTag registered = regTagService.saveRegTag(
                new RegTagRequest(" tag-1 ", "owner@example.com", "+358 40 123 4567"));

        assertEquals("tag-1", registered.getTagUid());
        verify(walletLifecycle).registerTag("tag-1");
    }

    @Test
    void deletionRequestsWalletRemovalThroughPort() {
        when(regTagRepository.deleteByTagUid("tag-1")).thenReturn(1L);

        regTagService.deleteRegTag("tag-1");

        verify(walletLifecycle).deleteTag("tag-1");
    }
}
