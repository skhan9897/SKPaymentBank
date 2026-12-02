package com.bank.skpaymentbank;

import com.bank.skpaymentbank.service.AccountVerificationService;
import com.bank.skpaymentbank.service.BankingDocumentBrandingService;
import com.bank.skpaymentbank.service.PublicReceiptVerificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DigitalDocumentsTest {

    @Test
    @DisplayName("Verify Centralized SK Bank Branding Colors & Typography")
    public void testBrandingService() {
        BankingDocumentBrandingService branding = new BankingDocumentBrandingService();
        assertEquals("SK BANK OF INDIA", branding.getBankName());
        assertEquals("#FF9933", branding.getPrimaryColorSaffron());
        assertEquals("#138808", branding.getSecondaryColorGreen());
        assertEquals("#000080", branding.getAccentColorNavy());

        assertTrue(branding.getBrandedHeaderHtml().contains("SK BANK OF INDIA"));
        assertTrue(branding.getBrandedFooterHtml().contains("DICGC"));
    }

    @Test
    @DisplayName("Verify Public Receipt Authenticity Verification")
    public void testPublicVerification() {
        PublicReceiptVerificationService service = new PublicReceiptVerificationService();
        var result = service.verifyReceiptAuthenticity("VER_1009823");
        assertNotNull(result);
        assertEquals("VERIFIED_AUTHENTIC", result.get("authenticityStatus"));
        assertEquals("SK Bank of India", result.get("bankName"));
    }
}
