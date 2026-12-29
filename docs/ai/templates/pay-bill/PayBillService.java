package example.wxjava;

import com.github.binarywang.wxpay.bean.request.WxPayApplyTradeBillV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayApplyBillV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.stereotype.Service;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;

@Service
public class PayBillService {
  public interface Imports {
    /** Authorize the operator and load this merchant's job, private directory and download limit. */
    Job findAuthorized(String operator, String merchant, String jobId);

    /**
     * Recheck authorization and synchronously import the verified file in one transaction.
     * Enforce uniqueness on merchant, date and type. Return false for stale or duplicate jobs.
     */
    boolean importOnce(String operator, Job job, String type, Path file) throws IOException;
  }

  public static final class Job {
    public final String jobId;
    public final String merchant;
    public final LocalDate date;
    public final Path directory;
    public final long maxBytes;

    public Job(String jobId, String merchant, LocalDate date, Path directory, long maxBytes) {
      this.jobId = jobId;
      this.merchant = merchant;
      this.date = date;
      this.directory = directory;
      this.maxBytes = maxBytes;
    }
  }

  private final WxPayService pay;
  private final Imports imports;

  public PayBillService(WxPayService pay, Imports imports) {
    this.pay = pay;
    this.imports = imports;
  }

  /** Download the uncompressed ALL bill for an approved direct merchant job. */
  public boolean load(String operator, String jobId) throws WxPayException, IOException {
    String merchant = pay.getConfig().getMchId();
    if (blank(operator) || blank(jobId) || blank(merchant) || !blank(pay.getConfig().getSubMchId())) {
      return false;
    }
    Job job = imports.findAuthorized(operator, merchant, jobId);
    if (job == null || !merchant.equals(job.merchant) || !jobId.equals(job.jobId)
        || job.date == null || job.directory == null || job.maxBytes <= 0) {
      return false;
    }
    WxPayApplyTradeBillV3Request request = new WxPayApplyTradeBillV3Request();
    request.setBillDate(job.date.toString());
    request.setBillType("ALL");
    WxPayApplyBillV3Result bill = pay.applyTradeBill(request);
    if (bill == null || blank(bill.getDownloadUrl())
        || !bill.getDownloadUrl().matches("https://api[.]mch[.]weixin[.]qq[.]com/v3/billdownload/file[?]token=[^#&\\s]+")
        || !"SHA1".equalsIgnoreCase(bill.getHashType()) || bill.getHashValue() == null
        || !bill.getHashValue().matches("[0-9a-fA-F]{40}")) {
      return false;
    }
    MessageDigest digest;
    try {
      digest = MessageDigest.getInstance("SHA-1");
    } catch (NoSuchAlgorithmException e) {
      throw new IOException(e);
    }
    Path file = Files.createTempFile(job.directory, "trade-", ".tmp");
    try (Closeable cleanup = () -> Files.deleteIfExists(file)) {
      long remaining = job.maxBytes;
      try (InputStream in = pay.downloadBill(bill.getDownloadUrl());
           OutputStream out = Files.newOutputStream(file)) {
        if (in == null) {
          return false;
        }
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) != -1) {
          if (count > remaining) {
            return false;
          }
          remaining -= count;
          digest.update(buffer, 0, count);
          out.write(buffer, 0, count);
        }
      }
      StringBuilder hex = new StringBuilder();
      for (byte value : digest.digest()) {
        hex.append(String.format("%02x", value & 255));
      }
      return remaining < job.maxBytes && bill.getHashValue().equalsIgnoreCase(hex.toString())
          && imports.importOnce(operator, job, "ALL", file);
    }
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
