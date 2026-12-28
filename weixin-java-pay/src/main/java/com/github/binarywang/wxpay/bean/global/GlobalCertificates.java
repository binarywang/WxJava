package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.security.cert.X509Certificate;
import java.util.List;

/** 境外平台证书列表，保留微信返回的启用和弃用时间，不自动更换验签器。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalCertificates implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private List<Entry> data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("serial_no")
    private String serialNo;

    /** 平台启用时间，RFC3339。 */
    @SerializedName(value = "effective_time", alternate = {"effective_time "})
    private String effectiveTime;

    /** 平台弃用时间，可能与证书有效期不同。 */
    @SerializedName(value = "expire_time", alternate = {"expire_time "})
    private String expireTime;

    @SerializedName("encrypt_certificate")
    private EncryptedCertificate encryptCertificate;

    /** 由 SDK 解密并核对序列号的证书，使用前还需检查启用、弃用时间和证书有效期。 */
    private transient X509Certificate certificate;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class EncryptedCertificate implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("algorithm")
    private String algorithm;

    @SerializedName("nonce")
    private String nonce;

    @SerializedName("associated_data")
    private String associatedData;

    @SerializedName("ciphertext")
    private String ciphertext;
  }
}
