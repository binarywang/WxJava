package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.common.api.WxConsts;

import java.io.Serializable;

/**
 * The type Wx cp xml out video message.
 */
@WxXmlAlias("xml")
@Data
@EqualsAndHashCode(callSuper = false)
public class WxCpXmlOutVideoMessage extends WxCpXmlOutMessage {
  private static final long serialVersionUID = -8672761162722733622L;

  /**
   * The Video.
   */
  @WxXmlAlias("Video")
  protected final Video video = new Video();

  /**
   * Instantiates a new Wx cp xml out video message.
   */
  public WxCpXmlOutVideoMessage() {
    this.msgType = WxConsts.XmlMsgType.VIDEO;
  }

  /**
   * Gets media id.
   *
   * @return the media id
   */
  public String getMediaId() {
    return this.video.getMediaId();
  }

  /**
   * Sets media id.
   *
   * @param mediaId the media id
   */
  public void setMediaId(String mediaId) {
    this.video.setMediaId(mediaId);
  }

  /**
   * Gets title.
   *
   * @return the title
   */
  public String getTitle() {
    return this.video.getTitle();
  }

  /**
   * Sets title.
   *
   * @param title the title
   */
  public void setTitle(String title) {
    this.video.setTitle(title);
  }

  /**
   * Gets description.
   *
   * @return the description
   */
  public String getDescription() {
    return this.video.getDescription();
  }

  /**
   * Sets description.
   *
   * @param description the description
   */
  public void setDescription(String description) {
    this.video.setDescription(description);
  }

  /**
   * The type Video.
   */
  @Data
  @WxXmlAlias("Video")
  public static class Video implements Serializable {
    private static final long serialVersionUID = -8672761162722733622L;

    @WxXmlAlias("MediaId")
    @WxXmlCData
    private String mediaId;

    @WxXmlAlias("Title")
    @WxXmlCData
    private String title;

    @WxXmlAlias("Description")
    @WxXmlCData
    private String description;

  }

}
