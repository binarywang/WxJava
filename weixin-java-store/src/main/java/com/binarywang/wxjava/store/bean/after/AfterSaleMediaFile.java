package com.binarywang.wxjava.store.bean.after;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 售后/纠纷/保障单媒体凭证（C2C 链接 / 临时访问 URL）。
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"picture", "video"})
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AfterSaleMediaFile implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 媒体类型。1：图片；2：视频 */
  @JsonProperty("type")
  private Integer type;

  /** 图片信息，type 为 1 时使用 */
  @JsonProperty("picture")
  private MediaContent picture;

  /** 视频信息，type 为 2 时使用 */
  @JsonProperty("video")
  private MediaContent video;

  /** 视频播放时长（秒），部分视频凭证场景可选返回/传入 */
  @JsonProperty("video_play_length")
  private Integer videoPlayLength;

  /**
   * 构造图片或视频媒体项（保留 3 参兼容）.
   *
   * @param type    媒体类型（1：图片；2：视频）
   * @param picture 图片信息
   * @param video   视频信息
   */
  public AfterSaleMediaFile(Integer type, MediaContent picture, MediaContent video) {
    this(type, picture, video, null);
  }

  /**
   * 媒体内容（包含 C2C 上传链接或查询返回的临时访问 URL）。
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"c2cUrl", "ticketUrl"})
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class MediaContent implements Serializable {
    private static final long serialVersionUID = 1L;

    /** C2C 上传返回链接（含 dis_k 等鉴权查询参数） */
    @JsonProperty("c2c_url")
    private String c2cUrl;

    /** 查询详情返回的临时访问 URL */
    @JsonProperty("ticket_url")
    private String ticketUrl;

    public MediaContent(String c2cUrl) {
      this(c2cUrl, null);
    }
  }
}
