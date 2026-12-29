package com.github.binarywang.wxpay.bean.fundstooversea;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 平台收付通跨境付款 - 获取购付汇账单文件下载链接应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012476132">获取购付汇账单文件下载链接</a>
 * </p>
 */
@Data
@NoArgsConstructor
@ToString(exclude = {"downloadUrl"})
public class FundsToOverseaBillDownloadUrlResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 哈希类型，例如 SHA1
   */
  @SerializedName("hash_type")
  private String hashType;

  /**
   * 原始账单（gzip需要解压缩）的摘要值，用于校验文件的完整性
   */
  @SerializedName("hash_value")
  private String hashValue;

  /**
   * 下载地址（含临时下载令牌，有效时间短，禁止明文打印或持久化）
   */
  @SerializedName("download_url")
  private String downloadUrl;
}
