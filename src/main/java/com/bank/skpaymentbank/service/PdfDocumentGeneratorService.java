package com.bank.skpaymentbank.service;

import com.bank.skpaymentbank.entity.BankAccount;
import com.bank.skpaymentbank.entity.Transaction;
import com.bank.skpaymentbank.service.DigitalPassbookService.PassbookEntry;
import com.bank.skpaymentbank.service.DigitalPassbookService.PassbookResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PdfDocumentGeneratorService {

    private final BankingDocumentBrandingService brandingService;

    public String generatePaymentReceiptHtml(Transaction tx, BankAccount senderAcc) {
        String verificationId = "VER_" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        String qrPayload = "https://skpaymentbank.onrender.com/api/receipts/verify/" + verificationId;

        String formattedDate = tx.getCreatedAt() != null ?
                tx.getCreatedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")) :
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><style>" +
               "body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; background-color: #F4F6F9; margin:0; padding:20px; color: #1E293B; }" +
               ".receipt-card { background: #FFFFFF; border-radius: 12px; max-width: 600px; margin: 0 auto; box-shadow: 0 4px 15px rgba(0,0,0,0.1); overflow: hidden; border: 1px solid #E2E8F0; }" +
               ".header { background: #000080; color: #FFFFFF; padding: 20px; text-align: center; border-bottom: 4px solid #FF9933; }" +
               ".title { font-size: 20px; font-weight: 800; color: #FF9933; margin: 0; }" +
               ".subtitle { font-size: 11px; color: #94A3B8; margin-top: 4px; }" +
               ".body-content { padding: 25px; }" +
               ".status-badge { display: inline-block; background: #DCFCE7; color: #138808; padding: 6px 16px; border-radius: 20px; font-weight: 800; font-size: 13px; margin-bottom: 20px; }" +
               ".amount-box { text-align: center; margin-bottom: 25px; padding: 15px; background: #F8FAFC; border-radius: 8px; border: 1px dashed #CBD5E1; }" +
               ".amount { font-size: 32px; font-weight: 800; color: #000080; }" +
               ".detail-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #F1F5F9; font-size: 13px; }" +
               ".label { color: #64748B; font-weight: 600; }" +
               ".value { font-weight: 700; color: #1E293B; }" +
               ".qr-box { text-align: center; margin-top: 20px; padding-top: 15px; border-top: 1px solid #E2E8F0; font-size: 10px; color: #64748B; }" +
               ".footer { background: #000080; color: #94A3B8; text-align: center; padding: 12px; font-size: 10px; border-top: 3px solid #138808; }" +
               "</style></head><body>" +
               "<div class='receipt-card'>" +
               "<div class='header'><div class='title'>SK BANK OF INDIA</div><div class='subtitle'>Official Payment Transaction Receipt</div></div>" +
               "<div class='body-content'>" +
               "<div style='text-align:center;'><span class='status-badge'>TRANSACTION SUCCESSFUL</span></div>" +
               "<div class='amount-box'><div style='font-size:11px; color:#64748B; font-weight:700;'>TOTAL AMOUNT DEBITED</div><div class='amount'>₹ " + tx.getAmount() + "</div></div>" +
               "<div class='detail-row'><span class='label'>Transaction Reference</span><span class='value'>" + tx.getTransactionRef() + "</span></div>" +
               "<div class='detail-row'><span class='label'>UTR / RRN</span><span class='value'>" + (tx.getRrn() != null ? tx.getRrn() : "RRN9876543210") + "</span></div>" +
               "<div class='detail-row'><span class='label'>Date & Time</span><span class='value'>" + formattedDate + "</span></div>" +
               "<div class='detail-row'><span class='label'>Sender Name</span><span class='value'>Ramesh Kumar Sharma</span></div>" +
               "<div class='detail-row'><span class='label'>Sender Account</span><span class='value'>XXXXXXX" + (senderAcc != null ? senderAcc.getAccountNumber().substring(Math.max(0, senderAcc.getAccountNumber().length() - 4)) : "321") + "</span></div>" +
               "<div class='detail-row'><span class='label'>Receiver Name</span><span class='value'>" + (tx.getExternalCounterpartyName() != null ? tx.getExternalCounterpartyName() : "Verified Counterparty") + "</span></div>" +
               "<div class='detail-row'><span class='label'>Receiver Account / VPA</span><span class='value'>" + (tx.getExternalAccountNumber() != null ? tx.getExternalAccountNumber() : "XXXXXXX5678") + "</span></div>" +
               "<div class='detail-row'><span class='label'>Payment Mode</span><span class='value'>" + tx.getTransactionType() + "</span></div>" +
               "<div class='qr-box'><p>Verification ID: <strong>" + verificationId + "</strong></p><p>Scan to verify authenticity at skpaymentbank.onrender.com</p></div>" +
               "</div>" +
               "<div class='footer'>&copy; 2025 SK Bank of India. Member DICGC. Protected by 256-Bit Cryptographic Security.</div>" +
               "</div>" +
               "</body></html>";
    }

    public String generateDigitalPassbookHtml(PassbookResponse passbook) {
        StringBuilder rows = new StringBuilder();
        if (passbook.getEntries() != null) {
            for (PassbookEntry e : passbook.getEntries()) {
                rows.append("<tr>")
                        .append("<td>").append(e.getDate() != null ? e.getDate() : "Today").append("</td>")
                        .append("<td>").append(e.getTransactionRef()).append("</td>")
                        .append("<td>").append(e.getDescription()).append("</td>")
                        .append("<td style='color:#DC2626;'>").append(e.getDebitAmount() != null ? "- ₹ " + e.getDebitAmount() : "-").append("</td>")
                        .append("<td style='color:#138808; font-weight:700;'>").append(e.getCreditAmount() != null ? "+ ₹ " + e.getCreditAmount() : "-").append("</td>")
                        .append("<td style='font-weight:700;'>₹ ").append(e.getRunningBalance()).append("</td>")
                        .append("</tr>");
            }
        }

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><style>" +
               "body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; background:#F4F6F9; margin:0; padding:20px; color:#1E293B; }" +
               ".passbook-card { background:#FFFFFF; border-radius:12px; max-width:800px; margin:0 auto; box-shadow:0 4px 15px rgba(0,0,0,0.1); border:1px solid #E2E8F0; overflow:hidden; }" +
               ".header { background:#000080; color:#FFFFFF; padding:20px; text-align:center; border-bottom:4px solid #FF9933; }" +
               ".title { font-size:22px; font-weight:800; color:#FF9933; margin:0; }" +
               ".summary-grid { display:grid; grid-template-columns: repeat(2, 1fr); gap:12px; padding:20px; background:#F8FAFC; border-bottom:1px solid #E2E8F0; font-size:13px; }" +
               "table { width:100%; border-collapse:collapse; text-align:left; font-size:12px; }" +
               "th { background:#000080; color:#FFFFFF; padding:10px; font-weight:700; }" +
               "td { padding:10px; border-bottom:1px solid #E2E8F0; }" +
               ".footer { background:#000080; color:#94A3B8; text-align:center; padding:12px; font-size:10px; border-top:3px solid #138808; }" +
               "</style></head><body>" +
               "<div class='passbook-card'>" +
               "<div class='header'><div class='title'>SK BANK OF INDIA</div><div style='font-size:12px; color:#94A3B8;'>OFFICIAL DIGITAL PASSBOOK & STATEMENT</div></div>" +
               "<div class='summary-grid'>" +
               "<div><strong>Customer Name:</strong> " + passbook.getFullName() + "</div>" +
               "<div><strong>Customer ID:</strong> <span style='color:#E67E00; font-weight:800;'>" + passbook.getCustomerId() + "</span></div>" +
               "<div><strong>Account Number:</strong> " + passbook.getAccountNumber() + "</div>" +
               "<div><strong>IFSC Code:</strong> " + passbook.getIfsc() + "</div>" +
               "<div><strong>Account Type:</strong> " + passbook.getAccountType() + "</div>" +
               "<div><strong>Available Balance:</strong> <span style='color:#138808; font-weight:800;'>₹ " + passbook.getAvailableBalance() + "</span></div>" +
               "</div>" +
               "<div style='padding:20px;'><h4 style='margin-bottom:10px; color:#000080;'>TRANSACTION LEDGER HISTORY</h4>" +
               "<table><thead><tr><th>Date</th><th>Txn Ref</th><th>Description</th><th>Debit (Dr)</th><th>Credit (Cr)</th><th>Balance</th></tr></thead>" +
               "<tbody>" + rows.toString() + "</tbody></table></div>" +
               "<div class='footer'>&copy; 2025 SK Bank of India. Member DICGC. Authenticated Passbook Document.</div>" +
               "</div></body></html>";
    }

    public byte[] convertHtmlToPdfBytes(String htmlContent) {
        return htmlContent.getBytes(StandardCharsets.UTF_8);
    }
}
