package me.chanjar.weixin.mp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.common.api.WxConsts;

import java.io.Serializable;

@Data
@WxXmlAlias("xml")
@JacksonXmlRootElement(localName = "xml")
@EqualsAndHashCode(callSuper = true)
public class WxMpXmlOutMusicMessage extends WxMpXmlOutMessage {
  private static final long serialVersionUID = -4159937804975448945L;

  @WxXmlAlias("Music")
  @JacksonXmlProperty(localName = "Music")
  protected final Music music = new Music();

  public WxMpXmlOutMusicMessage() {
    this.msgType = WxConsts.XmlMsgType.MUSIC;
  }

  @Data
  @WxXmlAlias("Music")
  @JacksonXmlRootElement(localName = "Music")
  public static class Music implements Serializable {
    private static final long serialVersionUID = -5492592401691895334L;

    @WxXmlAlias("Title")
    @WxXmlCData
    @JacksonXmlProperty(localName = "Title")
    @JacksonXmlCData
    private String title;

    @WxXmlAlias("Description")
    @WxXmlCData
    @JacksonXmlProperty(localName = "Description")
    @JacksonXmlCData
    private String description;

    @WxXmlAlias("ThumbMediaId")
    @WxXmlCData
    @JacksonXmlProperty(localName = "ThumbMediaId")
    @JacksonXmlCData
    private String thumbMediaId;

    @WxXmlAlias("MusicUrl")
    @WxXmlCData
    @JacksonXmlProperty(localName = "MusicUrl")
    @JacksonXmlCData
    private String musicUrl;

    @WxXmlAlias("HQMusicUrl")
    @WxXmlCData
    @JacksonXmlProperty(localName = "HQMusicUrl")
    @JacksonXmlCData
    private String hqMusicUrl;
  }

  public String getTitle() {
    return this.music.title;
  }

  public void setTitle(String title) {
    this.music.title = title;
  }

  public String getDescription() {
    return this.music.description;
  }

  public void setDescription(String description) {
    this.music.description = description;
  }

  public String getThumbMediaId() {
    return this.music.thumbMediaId;
  }

  public void setThumbMediaId(String thumbMediaId) {
    this.music.thumbMediaId = thumbMediaId;
  }

  public String getMusicUrl() {
    return this.music.musicUrl;
  }

  public void setMusicUrl(String musicUrl) {
    this.music.musicUrl = musicUrl;
  }

  public String getHqMusicUrl() {
    return this.music.hqMusicUrl;
  }

  public void setHqMusicUrl(String hqMusicUrl) {
    this.music.hqMusicUrl = hqMusicUrl;
  }

}
