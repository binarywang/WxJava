package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.common.api.WxConsts;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * The type Wx cp xml out news message.
 */
@WxXmlAlias("xml")
@Data
@EqualsAndHashCode(callSuper = true)
public class WxCpXmlOutNewsMessage extends WxCpXmlOutMessage {
  private static final long serialVersionUID = -5796178637883178826L;

  /**
   * The Articles.
   */
  @WxXmlAlias("Articles")
  protected final List<Item> articles = new ArrayList<>();

  /**
   * The Article count.
   */
  @WxXmlAlias("ArticleCount")
  protected int articleCount;

  /**
   * Instantiates a new Wx cp xml out news message.
   */
  public WxCpXmlOutNewsMessage() {
    this.msgType = WxConsts.XmlMsgType.NEWS;
  }


  /**
   * Add article.
   *
   * @param item the item
   */
  public void addArticle(Item item) {
    this.articles.add(item);
    this.articleCount = this.articles.size();
  }

  /**
   * The type Item.
   */
  @WxXmlAlias("item")
  @Data
  public static class Item implements Serializable {
    private static final long serialVersionUID = -8672761162722733622L;

    @WxXmlAlias("Title")
    @WxXmlCData
    private String title;

    @WxXmlAlias("Description")
    @WxXmlCData
    private String description;

    @WxXmlAlias("PicUrl")
    @WxXmlCData
    private String picUrl;

    @WxXmlAlias("Url")
    @WxXmlCData
    private String url;

  }

}
