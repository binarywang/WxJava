package com.binarywang.wxjava.store.bean.vip;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 小店获取关联小程序信息响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/wxamember/shop/api_v3_getwxainfo.html">小店获取关联小程序信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class VipWxaInfoResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 关联的小程序 appid
   */
  @JsonProperty("wxa_appid")
  private String wxaAppid;

  /**
   * 关联小程序信息
   */
  @JsonProperty("info")
  private WxaInfo info;

  /**
   * 状态（1：上线，2：未上线，3：上线前测试状态）
   */
  @JsonProperty("state")
  private Integer state;

  /**
   * 关联小程序详细信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class WxaInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 小程序会员页面路径配置
     */
    @JsonProperty("paths")
    private Paths paths;

    /**
     * 小程序测试白名单用户 openid 列表
     */
    @JsonProperty("whitelist_openids")
    private List<String> whitelistOpenids;

    /**
     * 下单页权益展示信息
     */
    @JsonProperty("display_info")
    private DisplayInfo displayInfo;
  }

  /**
   * 小程序会员路径配置
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class Paths implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 小程序会员注册页面路径
     */
    @JsonProperty("register_path")
    private String registerPath;

    /**
     * 小程序会员权益页面路径
     */
    @JsonProperty("rights_path")
    private String rightsPath;
  }

  /**
   * 下单页权益展示信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class DisplayInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 下单页权益展示开关（1 为开，2 为关）
     */
    @JsonProperty("order_page_display")
    private Integer orderPageDisplay;
  }
}
