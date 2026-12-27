package me.chanjar.weixin.mp.util.requestexecuter.material;

import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;
import org.testng.annotations.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.testng.Assert.*;

public class MaterialDownloadResponseTest {
  @Test
  public void testLargeBinaryCanBeReadAgain() throws Exception {
    byte[] content = new byte[4 * 1024 * 1024];
    content[0] = (byte) 255;
    try (InputStream stream = MaterialDownloadResponse.open(content)) {
      assertEquals(stream.available(), content.length);
      assertEquals(stream.read(), 255);
      stream.reset();
      assertEquals(stream.read(), 255);
    }
  }

  @Test
  public void testMultibyteErrorBoundary() throws Exception {
    String template = "{\"errcode\":40007,\"errmsg\":\"\"}";
    String text = template.replace("\"\"", "\"" + StringUtils.repeat("错", 215 - template.length()) + "\"");
    try {
      MaterialDownloadResponse.open(text.getBytes(StandardCharsets.UTF_8));
      fail("215 字符以内的错误响应应抛出异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40007);
    }
    byte[] longer = (text + " ").getBytes(StandardCharsets.UTF_8);
    assertEquals(MaterialDownloadResponse.open(longer).available(), longer.length);
  }

  @Test
  public void testSmallBinary() throws Exception {
    assertEquals(MaterialDownloadResponse.open(new byte[]{0, 1, 2}).read(), 0);
  }
}
