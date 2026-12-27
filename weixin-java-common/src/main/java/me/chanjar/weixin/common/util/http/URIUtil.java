package me.chanjar.weixin.common.util.http;


import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.StringUtils;

public class URIUtil {

  private static final String ALLOWED_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-_.!~*'()";

  /**
   * 在片段标识之前追加已经编码的查询参数，不重复编码。
   *
   * @param uri 原始请求地址
   * @param query 不带前导问号的查询串，为 null 或空串时保持原地址
   * @return 追加参数后的地址
   */
  public static String appendQuery(String uri, String query) {
    if (StringUtils.isEmpty(query)) {
      return uri;
    }
    int fragment = uri.indexOf('#');
    String prefix = fragment < 0 ? uri : uri.substring(0, fragment);
    String suffix = fragment < 0 ? "" : uri.substring(fragment);
    int question = prefix.indexOf('?');
    String separator = "?";
    if (question >= 0) {
      separator = question == prefix.length() - 1 || prefix.endsWith("&") ? "" : "&";
    }
    return prefix + separator + query + suffix;
  }

  public static String encodeURIComponent(String input) {
    if (StringUtils.isEmpty(input)) {
      return input;
    }

    int l = input.length();
    StringBuilder o = new StringBuilder(l * 3);
    for (int i = 0; i < l; i++) {
      String e = input.substring(i, i + 1);
      if (!ALLOWED_CHARS.contains(e)) {
        byte[] b = e.getBytes(StandardCharsets.UTF_8);
        o.append(getHex(b));
        continue;
      }
      o.append(e);
    }
    return o.toString();
  }

  private static String getHex(byte[] buf) {
    StringBuilder o = new StringBuilder(buf.length * 3);
    for (byte aBuf : buf) {
      int n = aBuf & 0xff;
      o.append("%");
      if (n < 0x10) {
        o.append("0");
      }
      o.append(Long.toString(n, 16).toUpperCase());
    }
    return o.toString();
  }
}
