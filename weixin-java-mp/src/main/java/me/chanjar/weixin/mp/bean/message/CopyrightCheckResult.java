package me.chanjar.weixin.mp.bean.message;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

import java.io.Serializable;
import java.util.List;

/**
 * 群发消息事件 {@code MASSSENDJOBFINISH} 的原创校验结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/subscription/guide/product/message/Batch_Sends.html">群发消息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@WxXmlAlias("CopyrightCheckResult")
@JacksonXmlRootElement(localName = "CopyrightCheckResult")
public class CopyrightCheckResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 校验文章数量
   */
  @WxXmlAlias("Count")
  @JacksonXmlProperty(localName = "Count")
  private Long count;

  /**
   * 各个单图文校验结果列表
   */
  @WxXmlAlias("ResultList")
  @JacksonXmlElementWrapper(localName = "ResultList")
  @JacksonXmlProperty(localName = "item")
  private List<Item> resultList;

  /**
   * 整体校验结果状态
   */
  @WxXmlAlias("CheckState")
  @JacksonXmlProperty(localName = "CheckState")
  private Integer checkState;

  /**
   * 单图文原创校验详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @WxXmlAlias("item")
  @JacksonXmlRootElement(localName = "item")
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 群发文章序号，从 1 开始
     */
    @WxXmlAlias("ArticleIdx")
    @JacksonXmlProperty(localName = "ArticleIdx")
    private Integer articleIdx;

    /**
     * 用户声明文章状态（0：未声明原创；1：声明原创；2：声明转载）
     */
    @WxXmlAlias("UserDeclareState")
    @JacksonXmlProperty(localName = "UserDeclareState")
    private Integer userDeclareState;

    /**
     * 系统校验状态（0：尚未校验；1：校验中；11：校验通过；其他：校验未通过）
     */
    @WxXmlAlias("AuditState")
    @JacksonXmlProperty(localName = "AuditState")
    private Integer auditState;

    /**
     * 原创文章链接
     */
    @WxXmlAlias("OriginalArticleUrl")
    @WxXmlCData
    @JacksonXmlProperty(localName = "OriginalArticleUrl")
    @JacksonXmlCData
    private String originalArticleUrl;

    /**
     * 原创文章类型
     */
    @WxXmlAlias("OriginalArticleType")
    @JacksonXmlProperty(localName = "OriginalArticleType")
    private Integer originalArticleType;

    /**
     * 是否允许转载（0：不允许；1：允许）
     */
    @WxXmlAlias("CanReprint")
    @JacksonXmlProperty(localName = "CanReprint")
    private Integer canReprint;

    /**
     * 是否需要替换正文内容（0：不需要；1：需要）
     */
    @WxXmlAlias("NeedReplaceContent")
    @JacksonXmlProperty(localName = "NeedReplaceContent")
    private Integer needReplaceContent;

    /**
     * 是否需要展示转载来源（0：不需要；1：需要）
     */
    @WxXmlAlias("NeedShowReprintSource")
    @JacksonXmlProperty(localName = "NeedShowReprintSource")
    private Integer needShowReprintSource;
  }
}
