package me.chanjar.weixin.mp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import java.io.Serializable;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

/**
 * <pre>
 *  Created by BinaryWang on 2017/5/4.
 * </pre>
 *
 * @author Binary Wang
 */
@Data
@WxXmlAlias("ScanCodeInfo")
@JacksonXmlRootElement(localName = "ScanCodeInfo")
public class ScanCodeInfo implements Serializable {
  private static final long serialVersionUID = 4745181270645050122L;

  /**
   * 扫描类型，一般是qrcode.
   */
  @WxXmlAlias("ScanType")
  @WxXmlCData
  @JacksonXmlProperty(localName = "ScanType")
  @JacksonXmlCData
  private String scanType;

  /**
   * 扫描结果，即二维码对应的字符串信息.
   */
  @WxXmlAlias("ScanResult")
  @WxXmlCData
  @JacksonXmlProperty(localName = "ScanResult")
  @JacksonXmlCData
  private String scanResult;

  @Override
  public String toString() {
    return WxMpGsonBuilder.create().toJson(this);
  }

}
