package com.bank.skpaymentbank.service;

import lombok.Getter;
import org.springframework.stereotype.Service;

@Service
@Getter
public class BankingDocumentBrandingService {

    private final String bankName = "SK BANK OF INDIA";
    private final String shortName = "SK Payment Bank";
    private final String tagline = "Digital Payment Banking Platform";

    // SK Bank Tricolor Palette
    private final String primaryColorSaffron = "#FF9933";
    private final String secondaryColorGreen = "#138808";
    private final String accentColorNavy = "#000080";
    private final String backgroundColorLight = "#F4F6F9";
    private final String textDark = "#1E293B";

    private final String supportPhone = "1800-123-4567 (Toll Free)";
    private final String supportEmail = "customercare@skbank.com";
    private final String websiteUrl = "https://skpaymentbank.onrender.com";
    private final String headOfficeAddress = "SK Bank Tower, Bandra Kurla Complex, Mumbai, Maharashtra - 400051";

    public String getBrandedHeaderHtml() {
        return "<div style='background-color:#000080; color:#FFFFFF; padding:15px; text-align:center; font-family:sans-serif; border-bottom:4px solid #FF9933;'>" +
               "<h1 style='margin:0; font-size:22px; color:#FF9933;'>" + bankName + "</h1>" +
               "<p style='margin:4px 0 0 0; font-size:12px; color:#94A3B8;'>" + tagline + "</p>" +
               "</div>";
    }

    public String getBrandedFooterHtml() {
        return "<div style='background-color:#000080; color:#94A3B8; padding:12px; text-align:center; font-size:10px; font-family:sans-serif; border-top:3px solid #138808; margin-top:30px;'>" +
               "<p style='margin:0;'>&copy; 2025 " + bankName + ". All Rights Reserved. Member DICGC.</p>" +
               "<p style='margin:4px 0 0 0;'>Support: " + supportPhone + " | Email: " + supportEmail + "</p>" +
               "</div>";
    }
}
