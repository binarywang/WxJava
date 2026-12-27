package me.chanjar.weixin.mp.util.requestexecuter.material;

import com.google.gson.JsonSyntaxException;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class MaterialDownloadResponse {
  private static final int MAX_ERROR_CHARS = 215;

  private MaterialDownloadResponse() {
  }

  static InputStream open(byte[] content) throws WxErrorException {
    // UTF-8 每个 UTF-16 代码单元最多占 3 字节，较长的素材无需整包解码。
    if (content.length <= MAX_ERROR_CHARS * 3) {
      String text = new String(content, StandardCharsets.UTF_8);
      if (text.length() <= MAX_ERROR_CHARS) {
        try {
          WxError error = WxGsonBuilder.create().fromJson(text, WxError.class);
          if (error != null && error.getErrorCode() != 0) {
            throw new WxErrorException(error);
          }
        } catch (JsonSyntaxException ignored) {
          // 短二进制素材也可能进入此分支，原样返回。
          return new ByteArrayInputStream(content);
        }
      }
    }
    return new ByteArrayInputStream(content);
  }
}
