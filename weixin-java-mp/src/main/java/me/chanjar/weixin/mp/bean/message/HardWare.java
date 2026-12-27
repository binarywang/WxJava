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
@WxXmlAlias("HardWare")
@JacksonXmlRootElement(localName = "HardWare")
public class HardWare implements Serializable {
  private static final long serialVersionUID = -1295785297354896461L;

  /**
   * 消息展示，目前支持myrank(排行榜)
   */
  @WxXmlAlias("MessageView")
  @WxXmlCData
  @JacksonXmlProperty(localName = "MessageView")
  @JacksonXmlCData
  private String messageView;

  /**
   * 消息点击动作，目前支持ranklist(点击跳转排行榜)
   */
  @WxXmlAlias("MessageAction")
  @WxXmlCData
  @JacksonXmlProperty(localName = "MessageAction")
  @JacksonXmlCData
  private String messageAction;

  @Override
  public String toString() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
