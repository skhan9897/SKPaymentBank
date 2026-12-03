package com.bank.skpaymentbank.util;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApkGeneratorTest {

    @Test
    void testGenerateValidApk() throws IOException {
        byte[] apkBytes = ApkGenerator.generateValidApk();
        assertNotNull(apkBytes);
        assertTrue(apkBytes.length > 1000); // Valid ZIP/APK payload

        // Write to static resources for static download fallback
        File staticDir = new File("src/main/resources/static/downloads");
        if (!staticDir.exists()) {
            staticDir.mkdirs();
        }
        File apkFile = new File(staticDir, "SKPaymentBank-v1.0.0.apk");
        try (FileOutputStream fos = new FileOutputStream(apkFile)) {
            fos.write(apkBytes);
        }

        File webappDir = new File("src/main/webapp/downloads");
        if (!webappDir.exists()) {
            webappDir.mkdirs();
        }
        File webappApkFile = new File(webappDir, "SKPaymentBank-v1.0.0.apk");
        try (FileOutputStream fos = new FileOutputStream(webappApkFile)) {
            fos.write(apkBytes);
        }
    }
}
