package com.binarywang.wxjava.store.bean.fund.qrcode;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 二维码响应
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"qrcodeBuf"})
public class QrCodeResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 4521008628337929496L;
  /** 二维码(base64编码二进制,需要base64解码) */
  @JsonProperty("qrcode_buf")
  private String qrcodeBuf;

}
