package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayApplyTradeBillV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayApplyBillV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.PayBillService.Imports;
import example.wxjava.PayBillService.Job;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class PayBillTest {
  private static final String PATH = "/wechat/pay/trade-bills/job/import";
  private static final String URL = "https://api.mch.weixin.qq.com/v3/billdownload/file?token=fixture%2Btoken";
  private static final String HASH = "A9993E364706816ABA3E25717850C26C9CD0D89D";
  private static final byte[] DATA = {'a', 'b', 'c'};

  private static WxPayApplyBillV3Result bill(String url, String type, String hash) {
    WxPayApplyBillV3Result result = new WxPayApplyBillV3Result();
    result.setDownloadUrl(url);
    result.setHashType(type);
    result.setHashValue(hash);
    return result;
  }

  private static final class Fixture implements Closeable {
    final Path directory;
    final Path other;
    final Job job;
    final Imports imports = mock(Imports.class);
    final MockMvc mvc;

    Fixture(WxPayService pay) throws IOException {
      directory = Files.createTempDirectory("bill-test-");
      other = Files.createFile(directory.resolve("other"));
      job = new Job("job", "merchant", LocalDate.of(2025, 1, 2), directory, 3);
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(imports.findAuthorized("admin", "merchant", "job")).thenReturn(job);
      mvc = MockMvcBuilders.standaloneSetup(new PayBillController(new PayBillService(pay, imports))).build();
    }

    @Override
    public void close() throws IOException {
      try (Stream<Path> files = Files.list(directory)) {
        assertTrue(Files.exists(other));
        assertEquals(files.count(), 1L);
      } finally {
        Files.deleteIfExists(other);
        Files.delete(directory);
      }
    }
  }

  @Test
  public void importVerifiedBytesOnlyOnce() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    try (Fixture f = new Fixture(pay)) {
      when(pay.applyTradeBill(any())).thenReturn(bill(URL, "sha1", HASH));
      InputStream stream = mock(InputStream.class);
      when(stream.read(any(byte[].class))).thenAnswer(call -> {
        byte[] buffer = call.getArgument(0);
        buffer[0] = 'a';
        return 1;
      }).thenAnswer(call -> {
        byte[] buffer = call.getArgument(0);
        buffer[0] = 'b';
        buffer[1] = 'c';
        return 2;
      }).thenReturn(-1);
      when(pay.downloadBill(URL)).thenReturn(stream).thenReturn(new ByteArrayInputStream(DATA));
      when(f.imports.importOnce(eq("admin"), same(f.job), eq("ALL"), any())).thenAnswer(call -> {
        verify(stream).close();
        Path file = call.getArgument(3);
        assertEquals(file.getParent(), f.directory);
        assertTrue(Arrays.equals(Files.readAllBytes(file), DATA));
        return true;
      }).thenReturn(false);
      f.mvc.perform(post(PATH).principal(() -> "admin").param("date", "1999-01-01").param("url", "other"))
          .andExpect(status().isNoContent()).andExpect(content().string(""));
      ArgumentCaptor<WxPayApplyTradeBillV3Request> request = ArgumentCaptor.forClass(WxPayApplyTradeBillV3Request.class);
      verify(pay).applyTradeBill(request.capture());
      assertEquals(request.getValue().getBillDate(), "2025-01-02");
      assertEquals(request.getValue().getBillType(), "ALL");
      assertNull(request.getValue().getTarType());
      f.mvc.perform(post(PATH).principal(() -> "admin")).andExpect(status().isConflict());
      verify(f.imports, times(2)).importOnce(eq("admin"), same(f.job), eq("ALL"), any());
    }
  }

  @Test
  public void rejectMissingOrForeignJobBeforeApplication() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    try (Fixture f = new Fixture(pay)) {
      f.mvc.perform(post(PATH)).andExpect(status().isUnauthorized());
      f.mvc.perform(post(PATH).principal(() -> "denied")).andExpect(status().isConflict());
      when(f.imports.findAuthorized("admin", "merchant", "job"))
          .thenReturn(new Job("job", "other", f.job.date, f.directory, 3));
      f.mvc.perform(post(PATH).principal(() -> "admin")).andExpect(status().isConflict());
      verify(pay, never()).applyTradeBill(any());
    }
  }

  @Test
  public void noImportForInvalidMetadataOrContent() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    try (Fixture f = new Fixture(pay)) {
      when(pay.applyTradeBill(any())).thenReturn(bill(URL, "MD5", HASH))
          .thenReturn(bill("https://example.invalid/file", "SHA1", HASH))
          .thenReturn(bill(URL, "SHA1", HASH))
          .thenReturn(bill(URL, "SHA1", "da39a3ee5e6b4b0d3255bfef95601890afd80709"))
          .thenReturn(bill(URL, "SHA1", HASH))
          .thenReturn(bill(URL, "SHA1", "81fe8bfe87576c3ecb22426f8e57847382917acf"));
      f.mvc.perform(post(PATH).principal(() -> "admin")).andExpect(status().isConflict());
      f.mvc.perform(post(PATH).principal(() -> "admin")).andExpect(status().isConflict());
      verify(pay, never()).downloadBill(anyString());
      when(pay.downloadBill(URL)).thenReturn(null).thenReturn(new ByteArrayInputStream(new byte[0]))
          .thenReturn(new ByteArrayInputStream(new byte[]{1})).thenReturn(new ByteArrayInputStream(new byte[]{'a', 'b', 'c', 'd'}));
      for (int i = 0; i < 4; i++) {
        f.mvc.perform(post(PATH).principal(() -> "admin")).andExpect(status().isConflict());
      }
      verify(pay, times(4)).downloadBill(URL);
      verify(f.imports, never()).importOnce(any(), any(), any(), any());
    }
  }

  @Test
  public void cleanUpAfterTransportOrImportFailure() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    try (Fixture f = new Fixture(pay)) {
      when(pay.applyTradeBill(any())).thenThrow(new WxPayException("denied")).thenReturn(bill(URL, "SHA1", HASH));
      InputStream broken = mock(InputStream.class);
      when(broken.read(any(byte[].class))).thenThrow(new IOException("interrupted"));
      when(pay.downloadBill(URL)).thenReturn(broken).thenReturn(new ByteArrayInputStream(DATA));
      when(f.imports.importOnce(any(), any(), any(), any())).thenThrow(new IOException("storage"));
      f.mvc.perform(post(PATH).principal(() -> "admin")).andExpect(status().isBadGateway());
      f.mvc.perform(post(PATH).principal(() -> "admin")).andExpect(status().isInternalServerError());
      verify(broken).close();
      verify(f.imports, never()).importOnce(any(), any(), any(), any());
      f.mvc.perform(post(PATH).principal(() -> "admin")).andExpect(status().isInternalServerError());
      verify(f.imports).importOnce(eq("admin"), same(f.job), eq("ALL"), any());
    }
  }
}
