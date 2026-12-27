package me.chanjar.weixin.common.util;

import org.apache.commons.lang3.RegExUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

/**
 * <pre>
 *  数据处理工具类
 *  Created by BinaryWang on 2018/5/8.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class DataUtils {
  /**
   * 检查多账号配置是否包含重复的 AppID，两个 null 也视为重复。
   *
   * @param apps 账号配置集合
   * @param appId 获取账号 AppID 的函数
   * @param <T> 账号配置类型
   * @return 发现重复 AppID 时返回 true
   */
  public static <T> boolean hasDuplicateAppId(Collection<T> apps, Function<T, String> appId) {
    if (apps.size() < 2) {
      return false;
    }
    Set<String> seen = new HashSet<>();
    for (T app : apps) {
      if (!seen.add(appId.apply(app))) {
        return true;
      }
    }
    return false;
  }

  /**
   * 将数据中包含的secret字符使用星号替换，防止日志打印时被输出
   */
  public static <E> E handleDataWithSecret(E data) {
    E dataForLog = data;
    if (data instanceof String) {
      String stringData = (String) data;
      stringData = RegExUtils.replaceAll(stringData, "(^|[?&])secret=[^&]*", "$1secret=******");
      dataForLog = (E) RegExUtils.replaceAll(stringData, "(\\\"openid\\\"\\s*:\\s*\\\")[^\\\"]*(\\\")", "$1******$2");
    }
    return dataForLog;
  }
}
