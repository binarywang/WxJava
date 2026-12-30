package com.binarywang.wxjava.store.bean.message.common;

import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * API 变更日志回调消息（api_diff）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/common_callback/API_change_log_callback.html">API 变更日志回调</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class ApiDiffMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * API 变更日志文档链接
   */
  @JsonProperty("changelog_url")
  @JacksonXmlProperty(localName = "changelog_url")
  private String changelogUrl;

  /**
   * API 变更详情数组
   */
  @JsonProperty("api_changes")
  @JacksonXmlElementWrapper(useWrapping = false)
  @JacksonXmlProperty(localName = "api_changes")
  private List<ApiChange> apiChanges;

  /**
   * API 变更发生时间，Unix 时间戳（秒）
   */
  @JsonProperty("change_time")
  @JacksonXmlProperty(localName = "change_time")
  private Long changeTime;

  /**
   * API 变更详情
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class ApiChange implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * API 中文名称
     */
    @JsonProperty("chinese_name")
    @JacksonXmlProperty(localName = "chinese_name")
    private String chineseName;

    /**
     * API 接口路径（CGI 路径）
     */
    @JsonProperty("cgi_path")
    @JacksonXmlProperty(localName = "cgi_path")
    private String cgiPath;

    /**
     * API 官方文档链接
     */
    @JsonProperty("doc_url")
    @JacksonXmlProperty(localName = "doc_url")
    private String docUrl;

    /**
     * API 具体变更内容描述
     */
    @JsonProperty("change_content")
    @JacksonXmlProperty(localName = "change_content")
    private String changeContent;
  }

  @Override
  public String toString() {
    return "ApiDiffMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }
}
