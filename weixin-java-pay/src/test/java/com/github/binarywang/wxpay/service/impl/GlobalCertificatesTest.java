package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalCertificates;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.testng.Assert.*;

public class GlobalCertificatesTest {
  private static final String KEY = "0123456789abcdef0123456789abcdef";

  private JsonObject entry(int serial, Instant start) throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair pair = generator.generateKeyPair();
    X500Name subject = new X500Name("CN=test");
    X509Certificate certificate = new JcaX509CertificateConverter().getCertificate(
      new JcaX509v3CertificateBuilder(subject, BigInteger.valueOf(serial), Date.from(start),
        Date.from(start.plusSeconds(86400)), subject, pair.getPublic())
        .build(new JcaContentSignerBuilder("SHA256withRSA").build(pair.getPrivate())));
    String pem = "-----BEGIN CERTIFICATE-----\n" + Base64.getEncoder().encodeToString(certificate.getEncoded())
      + "\n-----END CERTIFICATE-----\n";
    String nonce = "test-nonce" + serial;
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KEY.getBytes(StandardCharsets.UTF_8), "AES"),
      new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8)));
    cipher.updateAAD("certificate".getBytes(StandardCharsets.UTF_8));
    JsonObject encrypted = new JsonObject();
    encrypted.addProperty("algorithm", "AEAD_AES_256_GCM");
    encrypted.addProperty("associated_data", "certificate");
    encrypted.addProperty("nonce", nonce);
    encrypted.addProperty("ciphertext", Base64.getEncoder().encodeToString(cipher.doFinal(pem.getBytes(StandardCharsets.UTF_8))));
    JsonObject entry = new JsonObject();
    entry.addProperty("serial_no", Integer.toHexString(serial));
    entry.addProperty("effective_time", start.toString());
    entry.addProperty("expire_time", start.plusSeconds(82000).toString());
    entry.add("encrypt_certificate", encrypted);
    return entry;
  }

  private GlobalPayTestClient client(JsonObject... records) {
    JsonObject response = new JsonObject();
    JsonArray recordsJson = new JsonArray();
    for (JsonObject entry : records) {
      recordsJson.add(entry);
    }
    response.add("data", recordsJson);
    GlobalPayTestClient client = new GlobalPayTestClient(response.toString());
    client.getConfig().setApiV3Key(KEY);
    return client;
  }

  @Test
  public void decryptsCurrentAndUpcomingCertificateWithoutInstallingEither() throws Exception {
    Instant now = Instant.now();
    JsonObject upcoming = entry(43, now.plusSeconds(3600));
    upcoming.add("expire_time ", upcoming.remove("expire_time"));
    GlobalPayTestClient client = client(entry(42, now.minusSeconds(60)), upcoming);
    GlobalCertificates result = client.getGlobalTransactionService().downloadCertificates();
    client.check("GET", "/v3/global/certificates", null);
    assertEquals(result.getData().size(), 2);
    assertEquals(result.getData().get(0).getCertificate().getSerialNumber(), BigInteger.valueOf(42));
    assertEquals(result.getData().get(1).getSerialNo(), "2b");
    assertEquals(result.getData().get(1).getExpireTime(), now.plusSeconds(85600).toString());
    assertTrue(result.getData().get(1).getCertificate().getNotBefore().after(Date.from(now)));
  }

  @Test
  public void rejectsEmptyDataMismatchedSerialAndDamagedCertificate() throws Exception {
    JsonObject record = entry(42, Instant.now());
    GlobalPayTestClient empty = client();
    record.addProperty("serial_no", "2B");
    GlobalPayTestClient wrongSerial = client(record);
    record.addProperty("serial_no", "2A");
    record.getAsJsonObject("encrypt_certificate").addProperty("ciphertext", "dGVzdA==");
    GlobalPayTestClient damaged = client(record);
    record.getAsJsonObject("encrypt_certificate").addProperty("algorithm", "UNKNOWN");
    for (GlobalPayTestClient invalid : new GlobalPayTestClient[]{empty, wrongSerial, damaged, client(record)}) {
      try {
        invalid.getGlobalTransactionService().downloadCertificates();
        fail("不能接受无效证书应答");
      } catch (WxPayException e) {
        assertTrue(e.getMessage().contains("证书"));
      }
    }
  }
}
