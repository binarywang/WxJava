package me.chanjar.weixin.cp.bean.workbench;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 成员工作台展示数据。 */
@Getter
@Setter
@ToString(exclude = "data")
@Accessors(chain = true)
public class WxCpWorkBenchDataResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private UserData data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class UserData implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("type")
    private String type;

    @SerializedName("keydata")
    private KeyData keyData;

    @SerializedName("image")
    private Image image;

    @SerializedName("list")
    private ListData list;

    @SerializedName("webview")
    private WebView webView;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class KeyData implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("items")
    private List<KeyDataItem> items;
  }

  @Getter
  @Setter
  @ToString(exclude = {"key", "data", "jumpUrl", "pagePath"})
  @Accessors(chain = true)
  public static class KeyDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("key")
    private String key;

    @SerializedName("data")
    private String data;

    @SerializedName("jump_url")
    private String jumpUrl;

    @SerializedName("pagepath")
    private String pagePath;
  }

  @Getter
  @Setter
  @ToString(exclude = {"url", "jumpUrl", "pagePath"})
  @Accessors(chain = true)
  public static class Image implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("url")
    private String url;

    @SerializedName("jump_url")
    private String jumpUrl;

    @SerializedName("pagepath")
    private String pagePath;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ListData implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("items")
    private List<ListItem> items;
  }

  @Getter
  @Setter
  @ToString(exclude = {"title", "jumpUrl", "pagePath"})
  @Accessors(chain = true)
  public static class ListItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("title")
    private String title;

    @SerializedName("jump_url")
    private String jumpUrl;

    @SerializedName("pagepath")
    private String pagePath;
  }

  @Getter
  @Setter
  @ToString(exclude = {"url", "jumpUrl", "pagePath"})
  @Accessors(chain = true)
  public static class WebView implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("url")
    private String url;

    @SerializedName("jump_url")
    private String jumpUrl;

    @SerializedName("pagepath")
    private String pagePath;

    @SerializedName("enable_webview_click")
    private Boolean enableWebviewClick;

    @SerializedName("height")
    private String height;

    @SerializedName("hide_title")
    private Boolean hideTitle;
  }
}
