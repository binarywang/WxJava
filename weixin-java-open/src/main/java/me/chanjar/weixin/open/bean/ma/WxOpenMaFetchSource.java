package me.chanjar.weixin.open.bean.ma;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/** 预拉取或周期性更新的数据来源。 */
@Getter
public final class WxOpenMaFetchSource implements Serializable {
  private static final long serialVersionUID = 1L;

  private final String url;
  private final String env;
  private final String functionName;

  private WxOpenMaFetchSource(String url, String env, String functionName) {
    this.url = url;
    this.env = env;
    this.functionName = functionName;
  }

  /**
   * @param url 下载地址，域名须先加入第三方平台和小程序的业务域名
   * @return 开发者服务器数据源
   * @throws IllegalArgumentException 地址为空
   */
  public static WxOpenMaFetchSource server(String url) {
    if (StringUtils.isBlank(url)) {
      throw new IllegalArgumentException("下载地址不能为空");
    }
    return new WxOpenMaFetchSource(url, null, null);
  }

  /**
   * @param env 环境 ID
   * @param functionName 云函数名
   * @return 云函数数据源
   * @throws IllegalArgumentException 环境 ID 或函数名为空
   */
  public static WxOpenMaFetchSource cloudFunction(String env, String functionName) {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(functionName)) {
      throw new IllegalArgumentException("请提供环境 ID 和云函数名");
    }
    return new WxOpenMaFetchSource(null, env, functionName);
  }
}
