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
@WxXmlAlias("SendLocationInfo")
@JacksonXmlRootElement(localName = "SendLocationInfo")
public class SendLocationInfo implements Serializable {
  private static final long serialVersionUID = 6633214140499161130L;

  @WxXmlAlias("Location_X")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Location_X")
  @JacksonXmlCData
  private String locationX;

  @WxXmlAlias("Location_Y")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Location_Y")
  @JacksonXmlCData
  private String locationY;

  @WxXmlAlias("Scale")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Scale")
  @JacksonXmlCData
  private String scale;

  @WxXmlAlias("Label")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Label")
  @JacksonXmlCData
  private String label;

  @WxXmlAlias("Poiname")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Poiname")
  @JacksonXmlCData
  private String poiName;

  @Override
  public String toString() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
