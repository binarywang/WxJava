package example;

import com.github.binarywang.wxpay.bean.request.WxPayApplyTradeBillV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayApplyBillV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class TradeBillAcceptance {
  private final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
  private final BillImports imports;
  private final WxPayApplyBillV3Result bill = new WxPayApplyBillV3Result();
  private final IOException interrupted = new IOException("mock");
  private final WxPayException failure = new WxPayException("mock");
  private LocalDate date = LocalDate.of(2024, 2, 29);
  private byte[] data = new byte[17003];
  private String url = "https://example.org/bill?file=a%2Bb";
  private boolean closed;
  private boolean interrupt;
  private boolean missing;
  private boolean fail;
  private int applications;
  private int downloads;

  private TradeBillAcceptance(Path dir) throws Exception {
    imports = new BillImports(dir);
    imports.beforeImport = () -> assertTrue(closed);
    new Random(1).nextBytes(data);
    bill.setHashType("sha1");
    bill.setHashValue(hash(data));
    bill.setDownloadUrl(url);
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    when(pay.applyTradeBill(any(WxPayApplyTradeBillV3Request.class))).thenAnswer(call -> {
      applications++;
      WxPayApplyTradeBillV3Request request = call.getArgument(0);
      assertEquals(request.getBillDate(), date.toString());
      assertEquals(request.getBillType(), "ALL");
      assertNull(request.getTarType());
      return bill;
    });
    when(pay.downloadBill(anyString())).thenAnswer(call -> {
      downloads++;
      assertEquals((String) call.getArgument(0), url);
      if (fail) {
        throw failure;
      }
      if (missing) {
        return null;
      }
      closed = false;
      return new FilterInputStream(new ByteArrayInputStream(data)) {
        private int bytes;

        public int read(byte[] buffer, int offset, int length) throws IOException {
          if (interrupt && bytes > 0) {
            throw interrupted;
          }
          int count = super.read(buffer, offset, Math.min(length, 503));
          if (count > 0) {
            bytes += count;
          }
          return count;
        }

        public int read() throws IOException {
          if (interrupt && bytes++ > 0) {
            throw interrupted;
          }
          return super.read();
        }

        public void close() throws IOException {
          closed = true;
          super.close();
        }
      };
    });
  }

  private static String hash(byte[] bytes) throws Exception {
    StringBuilder result = new StringBuilder();
    for (byte b : MessageDigest.getInstance("SHA-1").digest(bytes)) {
      result.append(String.format("%02X", b & 255));
    }
    return result.toString();
  }

  private boolean load() throws Exception {
    int before = applications;
    int previous = downloads;
    try {
      return TradeBillAdapter.load(pay, imports, date);
    } finally {
      assertTrue(applications - before <= 1);
      assertTrue(downloads - previous <= 1);
      if (downloads > previous && !missing && !fail) {
        assertTrue(closed);
      }
      try (Stream<Path> files = Files.list(imports.directory)) {
        assertEquals(files.count(), 1L);
      }
      assertEquals(Files.readAllBytes(imports.directory.resolve("keep")), new byte[]{42});
    }
  }

  private void run() throws Exception {
    for (String blank : new String[]{null, "", "  "}) {
      when(pay.getConfig().getMchId()).thenReturn(blank);
      expectThrows(IllegalArgumentException.class, this::load);
    }
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    expectThrows(IllegalArgumentException.class, () -> TradeBillAdapter.load(pay, imports, null));
    assertEquals(applications, 0);
    for (String invalid : new String[]{null, "", "  "}) {
      bill.setDownloadUrl(invalid);
      assertFalse(load());
    }
    bill.setDownloadUrl(url);
    for (String type : new String[]{null, "SHA256"}) {
      bill.setHashType(type);
      assertFalse(load());
    }
    bill.setHashType("SHA1");
    for (String invalid : new String[]{null, "abc", hash(data).substring(1) + "Z"}) {
      bill.setHashValue(invalid);
      assertFalse(load());
    }
    assertEquals(downloads, 0);
    bill.setHashValue(hash(new byte[0]));
    assertFalse(load());
    assertEquals(downloads, 1);
    byte[] original = data;
    data = new byte[0];
    assertFalse(load());
    data = original;
    bill.setHashValue(hash(data));
    missing = true;
    assertFalse(load());
    missing = false;
    fail = true;
    assertSame(expectThrows(WxPayException.class, this::load), failure);
    fail = false;
    interrupt = true;
    assertSame(expectThrows(IOException.class, this::load), interrupted);
    interrupt = false;
    assertEquals(imports.attempts, 0);
    imports.failure = new IOException("mock import");
    assertSame(expectThrows(IOException.class, this::load), imports.failure);
    imports.failure = null;
    assertTrue(load());
    assertFalse(load());
    assertEquals(imports.rows.get(Arrays.asList("merchant", date.toString(), "ALL")), data);
    when(pay.getConfig().getMchId()).thenReturn("second");
    url = "https://example.org/next";
    bill.setDownloadUrl(url);
    bill.setHashType("sha1");
    bill.setHashValue(hash(data).toLowerCase(java.util.Locale.ROOT));
    assertTrue(load());
    date = date.plusDays(1);
    assertTrue(load());
    assertEquals(imports.rows.size(), 3);
    assertEquals(imports.attempts, 5);
    doReturn(null).when(pay).applyTradeBill(any(WxPayApplyTradeBillV3Request.class));
    int before = downloads;
    assertFalse(load());
    assertEquals(downloads, before);
  }

  public static void main(String[] args) throws Exception {
    Path dir = Files.createTempDirectory("trade-bill-");
    try {
      Files.write(dir.resolve("keep"), new byte[]{42});
      new TradeBillAcceptance(dir).run();
    } finally {
      try (Stream<Path> files = Files.list(dir)) {
        for (Path file : files.toArray(Path[]::new)) {
          Files.deleteIfExists(file);
        }
      }
      Files.delete(dir);
    }
  }
}
