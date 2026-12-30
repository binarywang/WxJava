package me.chanjar.weixin.channel.api.impl;

import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.CALLBACK_CHECK;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.CLEAR_API_QUOTA;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.CLEAR_QUOTA;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.CLEAR_QUOTA_BY_APP_SECRET;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_ADDRESS_CODE;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_API_DOMAIN_IP;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_API_QUOTA;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_CALLBACK_IP;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_IMG_URL;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_RID_INFO;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_SHOP_H5URL;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_SHOP_INFO;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_SHOP_QRCODE;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.GET_SHOP_TAGLINK;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.IMG_UPLOAD_URL;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.Basics.UPLOAD_QUALIFICATION_FILE;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.channel.api.WxChannelBasicService;
import me.chanjar.weixin.channel.bean.address.AddressCodeResponse;
import me.chanjar.weixin.channel.bean.base.ApiDomainIpResponse;
import me.chanjar.weixin.channel.bean.base.ApiQuotaResponse;
import me.chanjar.weixin.channel.bean.base.CallbackCheckResponse;
import me.chanjar.weixin.channel.bean.base.CallbackIpResponse;
import me.chanjar.weixin.channel.bean.base.RidInfoResponse;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;
import me.chanjar.weixin.channel.config.WxChannelConfig;
import me.chanjar.weixin.channel.bean.image.ChannelImageInfo;
import me.chanjar.weixin.channel.bean.image.ChannelImageResponse;
import me.chanjar.weixin.channel.bean.image.QualificationFileResponse;
import me.chanjar.weixin.channel.bean.image.UploadImageResponse;
import me.chanjar.weixin.channel.bean.shop.ShopH5UrlResponse;
import me.chanjar.weixin.channel.bean.shop.ShopInfoResponse;
import me.chanjar.weixin.channel.bean.shop.ShopQrCodeResponse;
import me.chanjar.weixin.channel.bean.shop.ShopTagLinkResponse;
import me.chanjar.weixin.channel.executor.ChannelFileUploadRequestExecutor;
import me.chanjar.weixin.channel.executor.ChannelMediaDownloadRequestExecutor;
import me.chanjar.weixin.channel.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.common.util.fs.FileUtils;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import org.apache.commons.lang3.StringUtils;

/**
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxChannelBasicServiceImpl implements WxChannelBasicService {
  private static final Set<String> CALLBACK_CHECK_ACTIONS = new HashSet<>(Arrays.asList("dns", "ping", "all"));
  private static final Set<String> CALLBACK_CHECK_OPERATORS =
    new HashSet<>(Arrays.asList("CHINANET", "UNICOM", "CAP", "DEFAULT"));

  /** 微信商店服务 */
  private final BaseWxChannelServiceImpl<?, ?> shopService;

  public WxChannelBasicServiceImpl(BaseWxChannelServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public ShopInfoResponse getShopInfo() throws WxErrorException {
    String resJson = shopService.get(GET_SHOP_INFO, null);
    return ResponseUtils.decode(resJson, ShopInfoResponse.class);
  }

  @Override
  public ChannelImageInfo uploadImg(int respType, String imgUrl) throws WxErrorException {
    String url = IMG_UPLOAD_URL + "?upload_type=1&resp_type=" + respType;
    String reqJson = GsonHelper.buildJsonObject("img_url", String.valueOf(imgUrl)).toString();
    String resJson = shopService.post(url, reqJson);
    UploadImageResponse response = ResponseUtils.decode(resJson, UploadImageResponse.class);
    return response.getImgInfo();
  }

  @Override
  public ChannelImageInfo uploadImg(int respType, File file, int height, int width) throws WxErrorException {
    String url = IMG_UPLOAD_URL + "?upload_type=0&resp_type=" + respType + "&height=" + height + "&width=" + width;
    RequestExecutor<String, File> executor = ChannelFileUploadRequestExecutor.create(shopService);
    String resJson = shopService.execute(executor, url, file);
    UploadImageResponse response = ResponseUtils.decode(resJson, UploadImageResponse.class);
    return response.getImgInfo();
  }

  @Override
  public QualificationFileResponse uploadQualificationFile(File file) throws WxErrorException {
    RequestExecutor<String, File> executor = ChannelFileUploadRequestExecutor.create(shopService);
    String resJson = shopService.execute(executor, UPLOAD_QUALIFICATION_FILE, file);
    return ResponseUtils.decode(resJson, QualificationFileResponse.class);
  }

  @Override
  public ChannelImageResponse getImg(String mediaId) throws WxErrorException {
    ChannelImageResponse rs;
    try {
      String url = GET_IMG_URL + "?media_id=" + mediaId;
      RequestExecutor<ChannelImageResponse, String> executor = ChannelMediaDownloadRequestExecutor.create(shopService,
        FileUtils.getTmpDir());
      rs = shopService.execute(executor, url, null);
    } catch (IOException e) {
      throw new WxErrorException(WxError.builder().errorMsg(e.getMessage()).build(), e);
    }
    if (rs == null) {
      rs = ResponseUtils.internalError(ChannelImageResponse.class);
    }
    return rs;
  }

  @Override
  public AddressCodeResponse getAddressCode(Integer code) throws WxErrorException {
    String reqJson = "{\"addr_code\": " + code + "}";
    String resJson = shopService.post(GET_ADDRESS_CODE, reqJson);
    return ResponseUtils.decode(resJson, AddressCodeResponse.class);
  }

  @Override
  public ShopH5UrlResponse getShopH5Url() throws WxErrorException {
    String resJson = shopService.post(GET_SHOP_H5URL, "{}");
    return ResponseUtils.decode(resJson, ShopH5UrlResponse.class);
  }

  @Override
  public ShopQrCodeResponse getShopQrCode(int qrcodeType) throws WxErrorException {
    String reqJson = "{\"qrcode_type\":" + qrcodeType + "}";
    String resJson = shopService.post(GET_SHOP_QRCODE, reqJson);
    return ResponseUtils.decode(resJson, ShopQrCodeResponse.class);
  }

  @Override
  public ShopTagLinkResponse getShopTagLink() throws WxErrorException {
    String resJson = shopService.post(GET_SHOP_TAGLINK, "{}");
    return ResponseUtils.decode(resJson, ShopTagLinkResponse.class);
  }

  @Override
  public WxChannelBaseResponse clearApiQuota(String cgiPath) throws WxErrorException {
    String request = GsonHelper.buildJsonObject("cgi_path", cgiPath).toString();
    String response = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      CLEAR_API_QUOTA, request);
    return ResponseUtils.decode(response, WxChannelBaseResponse.class);
  }

  @Override
  public ApiDomainIpResponse getApiDomainIp() throws WxErrorException {
    String response = shopService.executeWithoutLog(SimpleGetRequestExecutor.create(shopService),
      GET_API_DOMAIN_IP, null);
    return ResponseUtils.decode(response, ApiDomainIpResponse.class);
  }

  @Override
  public ApiQuotaResponse getApiQuota(String cgiPath) throws WxErrorException {
    if (StringUtils.isBlank(cgiPath) || !cgiPath.startsWith("/") || cgiPath.contains("://") || cgiPath.contains("?")) {
      throw new IllegalArgumentException("cgi_path 不能为空且必须以 '/' 开头，且不能包含域名或查询参数");
    }
    String request = GsonHelper.buildJsonObject("cgi_path", cgiPath).toString();
    String response = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      GET_API_QUOTA, request);
    return ResponseUtils.decode(response, ApiQuotaResponse.class);
  }

  @Override
  public WxChannelBaseResponse clearQuota() throws WxErrorException {
    WxChannelConfig config = shopService.getConfig();
    if (config == null || StringUtils.isBlank(config.getAppid())) {
      throw new IllegalArgumentException("当前未配置有效的 appid");
    }
    return clearQuota(config.getAppid());
  }

  @Override
  public WxChannelBaseResponse clearQuota(String appid) throws WxErrorException {
    if (StringUtils.isBlank(appid)) {
      throw new IllegalArgumentException("appid 不能为空");
    }
    String request = GsonHelper.buildJsonObject("appid", appid).toString();
    String response = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      CLEAR_QUOTA, request);
    return ResponseUtils.decode(response, WxChannelBaseResponse.class);
  }

  @Override
  public WxChannelBaseResponse clearQuotaByAppSecret() throws WxErrorException {
    WxChannelConfig config = shopService.getConfig();
    if (config == null || StringUtils.isBlank(config.getAppid()) || StringUtils.isBlank(config.getSecret())) {
      throw new IllegalArgumentException("当前未配置有效的 appid 或 appsecret");
    }
    return clearQuotaByAppSecret(config.getAppid(), config.getSecret());
  }

  @Override
  public WxChannelBaseResponse clearQuotaByAppSecret(String appid, String appsecret) throws WxErrorException {
    if (StringUtils.isBlank(appid) || StringUtils.isBlank(appsecret)) {
      throw new IllegalArgumentException("appid 和 appsecret 不能为空");
    }
    JsonObject params = new JsonObject();
    params.addProperty("appid", appid);
    params.addProperty("appsecret", appsecret);
    String response = shopService.executeWithoutAccessToken(SimplePostRequestExecutor.create(shopService),
      CLEAR_QUOTA_BY_APP_SECRET, params.toString());
    return ResponseUtils.decode(response, WxChannelBaseResponse.class);
  }

  @Override
  public RidInfoResponse getRidInfo(String rid) throws WxErrorException {
    if (StringUtils.isBlank(rid)) {
      throw new IllegalArgumentException("rid 不能为空");
    }
    String request = GsonHelper.buildJsonObject("rid", rid).toString();
    try {
      String response = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
        GET_RID_INFO, request);
      return ResponseUtils.decode(response, RidInfoResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public CallbackCheckResponse callbackCheck(String action, String checkOperator) throws WxErrorException {
    if (!CALLBACK_CHECK_ACTIONS.contains(action)) {
      throw new IllegalArgumentException("action 仅支持 dns、ping 或 all");
    }
    if (!CALLBACK_CHECK_OPERATORS.contains(checkOperator)) {
      throw new IllegalArgumentException("check_operator 仅支持 CHINANET、UNICOM、CAP 或 DEFAULT");
    }
    JsonObject params = new JsonObject();
    params.addProperty("action", action);
    params.addProperty("check_operator", checkOperator);
    String response = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      CALLBACK_CHECK, params.toString());
    return ResponseUtils.decode(response, CallbackCheckResponse.class);
  }

  @Override
  public CallbackIpResponse getCallbackIp() throws WxErrorException {
    String response = shopService.executeWithoutLog(SimpleGetRequestExecutor.create(shopService),
      GET_CALLBACK_IP, null);
    return ResponseUtils.decode(response, CallbackIpResponse.class);
  }

}
