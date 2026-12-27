package me.chanjar.weixin.mp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * @author plw on 2021/9/7 10:39 AM.
 * @version 1.0
 */
@Data
@WxXmlAlias("ArticleUrlResult")
@JacksonXmlRootElement(localName = "ArticleUrlResult")
public class ArticleUrlResult implements Serializable {

  @WxXmlAlias("ResultList")
  @JacksonXmlProperty(localName = "ResultList")
  private List<Item> resultList;

  @WxXmlAlias("Count")
  @JacksonXmlProperty(localName = "Count")
  private Long count;

  @Override
  public String toString() {
    return WxMpGsonBuilder.create().toJson(this);
  }

  @Data
  @WxXmlAlias("item")
  @JacksonXmlRootElement(localName = "item")
  public static class Item implements Serializable {

    @WxXmlAlias("ArticleIdx")
    @JacksonXmlProperty(localName = "ArticleIdx")
    private String articleIdx;

    @WxXmlAlias("ArticleUrl")
    @WxXmlCData
    @JacksonXmlProperty(localName = "ArticleUrl")
    @JacksonXmlCData
    private String articleUrl;

    @Override
    public String toString() {
      return WxMpGsonBuilder.create().toJson(this);
    }

  }
}
