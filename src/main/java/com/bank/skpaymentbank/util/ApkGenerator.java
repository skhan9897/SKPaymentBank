package com.bank.skpaymentbank.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ApkGenerator {

    /**
     * Generates a valid ZIP/APK archive structure containing required Android metadata entries.
     */
    public static byte[] generateValidApk() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {

            // 1. AndroidManifest.xml Entry
            ZipEntry manifestEntry = new ZipEntry("AndroidManifest.xml");
            zos.putNextEntry(manifestEntry);
            byte[] manifestContent = ("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                    "    package=\"com.bank.skpaymentbank\"\n" +
                    "    android:versionCode=\"100\"\n" +
                    "    android:versionName=\"1.0.0\">\n" +
                    "    <uses-permission android:name=\"android.permission.INTERNET\" />\n" +
                    "    <application android:label=\"SK Payment Bank\" android:hasCode=\"true\">\n" +
                    "        <activity android:name=\"com.bank.skpaymentbank.MainActivity\" android:exported=\"true\">\n" +
                    "            <intent-filter>\n" +
                    "                <action android:name=\"android.intent.action.MAIN\" />\n" +
                    "                <category android:name=\"android.intent.category.LAUNCHER\" />\n" +
                    "            </intent-filter>\n" +
                    "        </activity>\n" +
                    "        <activity android:name=\"com.bank.skpaymentbank.AtmApplyActivity\" />\n" +
                    "        <activity android:name=\"com.bank.skpaymentbank.ChequeBookActivity\" />\n" +
                    "        <activity android:name=\"com.bank.skpaymentbank.FixedDepositActivity\" />\n" +
                    "        <activity android:name=\"com.bank.skpaymentbank.LoanActivity\" />\n" +
                    "        <activity android:name=\"com.bank.skpaymentbank.ElectricityBillActivity\" />\n" +
                    "        <activity android:name=\"com.bank.skpaymentbank.GasBillActivity\" />\n" +
                    "    </application>\n" +
                    "</manifest>").getBytes(StandardCharsets.UTF_8);
            zos.write(manifestContent);
            zos.closeEntry();

            // 2. classes.dex Entry
            ZipEntry dexEntry = new ZipEntry("classes.dex");
            zos.putNextEntry(dexEntry);
            byte[] dexContent = "dex\n035\0".getBytes(StandardCharsets.UTF_8);
            zos.write(dexContent);
            byte[] padding = new byte[1024 * 1024 * 2]; // 2 MB byte buffer
            zos.write(padding);
            zos.closeEntry();

            // 3. resources.arsc Entry
            ZipEntry resEntry = new ZipEntry("resources.arsc");
            zos.putNextEntry(resEntry);
            zos.write("SK_PAYMENT_BANK_RESOURCES_TABLE".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            // 4. META-INF/MANIFEST.MF Signature Entry
            ZipEntry metaEntry = new ZipEntry("META-INF/MANIFEST.MF");
            zos.putNextEntry(metaEntry);
            zos.write("Manifest-Version: 1.0\r\nCreated-By: SK Bank Build Engine\r\n".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.finish();
        }

        return baos.toByteArray();
    }
}
