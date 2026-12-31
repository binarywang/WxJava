package com.binarywang.wxjava.store.api.impl;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.CALLBACK_CHECK;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.CLEAR_API_QUOTA;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.CLEAR_QUOTA;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.CLEAR_QUOTA_BY_APPSECRET;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_ADDRESS_CODE;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_API_DOMAIN_IP;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_API_QUOTA;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_CALLBACK_IP;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_RID_INFO;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_IMG_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_SHOP_H5URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_SHOP_INFO;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_SHOP_QRCODE;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_SHOP_TAGLINK;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.IMG_UPLOAD_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.IMG_UPLOAD_V2_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.UPLOAD_QUALIFICATION_FILE;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.VIDEO_FINISH_UPLOAD;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.VIDEO_GET_PLAY_INFO;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.VIDEO_INIT_UPLOAD;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.VIDEO_UPLOAD_PART;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Open.GET_DOWNLOAD_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Open.UPLOAD_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Wecom.GET_WECOM_ID_URL;

import com.binarywang.wxjava.store.bean.base.ApiDomainIpResponse;
import com.binarywang.wxjava.store.bean.base.ApiQuotaResponse;
import com.binarywang.wxjava.store.bean.base.CallbackCheckParam;
import com.binarywang.wxjava.store.bean.base.CallbackCheckResponse;
import com.binarywang.wxjava.store.bean.base.RidInfoResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreBasicService;
import com.binarywang.wxjava.store.bean.address.AddressCodeResponse;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.image.StoreImageInfo;
import com.binarywang.wxjava.store.bean.image.UploadImageV2Response;
import com.binarywang.wxjava.store.bean.image.StoreImageResponse;
import com.binarywang.wxjava.store.bean.image.QualificationFileResponse;
import com.binarywang.wxjava.store.bean.image.UploadImageResponse;
import com.binarywang.wxjava.store.bean.open.OpenDownloadUrlParam;
import com.binarywang.wxjava.store.bean.open.OpenDownloadUrlResponse;
import com.binarywang.wxjava.store.bean.open.OpenUploadResponse;
import com.binarywang.wxjava.store.bean.shop.ShopH5UrlResponse;
import com.binarywang.wxjava.store.bean.shop.ShopInfoResponse;
import com.binarywang.wxjava.store.bean.shop.ShopQrCodeResponse;
import com.binarywang.wxjava.store.bean.shop.ShopTagLinkResponse;
import com.binarywang.wxjava.store.bean.video.VideoPlayInfoResponse;
import com.binarywang.wxjava.store.bean.video.VideoUploadInitResponse;
import com.binarywang.wxjava.store.bean.video.VideoUploadPartResponse;
import com.binarywang.wxjava.store.bean.wecom.WecomIdParam;
import com.binarywang.wxjava.store.bean.wecom.WecomIdResponse;
import com.binarywang.wxjava.store.executor.StoreFileUploadRequestExecutor;
import com.binarywang.wxjava.store.executor.StoreMediaDownloadRequestExecutor;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import org.apache.commons.lang3.StringUtils;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.executor.CommonUploadRequestExecutor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;

/**
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreBasicServiceImpl implements WxStoreBasicService {

  /** 微信商店服务 */
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreBasicServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public ShopInfoResponse getShopInfo() throws WxErrorException {
    String resJson = shopService.get(GET_SHOP_INFO, null);
    return ResponseUtils.decode(resJson, ShopInfoResponse.class);
  }

  @Override
  public StoreImageInfo uploadImg(int respType, String imgUrl) throws WxErrorException {
    if ((respType != 0 && respType != 1) || StringUtils.isBlank(imgUrl)) {
      throw new IllegalArgumentException("respType必须为0或1且imgUrl不能为空");
    }
    String url = IMG_UPLOAD_URL + "?upload_type=1&resp_type=" + respType;
    String reqJson = GsonHelper.buildJsonObject("img_url", imgUrl).toString();
    String resJson = shopService.post(url, reqJson);
    UploadImageResponse response = ResponseUtils.decode(resJson, UploadImageResponse.class);
    return response.getImgInfo();
  }

  @Override
  public StoreImageInfo uploadImg(int respType, File file, int height, int width) throws WxErrorException {
    if ((respType != 0 && respType != 1) || file == null || !file.isFile() || file.length() == 0L
      || height < 0 || width < 0) {
      throw new IllegalArgumentException("respType必须为0或1，file必须为非空文件且height/width不能为负数");
    }
    String url = IMG_UPLOAD_URL + "?upload_type=0&resp_type=" + respType + "&height=" + height + "&width=" + width;
    RequestExecutor<String, File> executor = StoreFileUploadRequestExecutor.create(shopService);
    String resJson = shopService.execute(executor, url, file);
    UploadImageResponse response = ResponseUtils.decode(resJson, UploadImageResponse.class);
    return response.getImgInfo();
  }

  @Override
  public QualificationFileResponse uploadQualificationFile(File file) throws WxErrorException {
    if (file == null || !file.isFile() || file.length() == 0L) {
      throw new IllegalArgumentException("file必须为非空文件");
    }
    RequestExecutor<String, File> executor = StoreFileUploadRequestExecutor.create(shopService);
    String resJson = shopService.execute(executor, UPLOAD_QUALIFICATION_FILE, file);
    return ResponseUtils.decode(resJson, QualificationFileResponse.class);
  }

  @Override
  public StoreImageResponse getImg(String mediaId) throws WxErrorException {
    if (StringUtils.isBlank(mediaId)) {
      throw new IllegalArgumentException("mediaId不能为空");
    }
    String appId = shopService.getConfig().getAppid();
    StoreImageResponse rs;
    try {
      String url = GET_IMG_URL + "?media_id=" + SensitiveRequestUtils.encodeQueryValue(mediaId);
      File tempDirectory = new File(System.getProperty("java.io.tmpdir"), "wxjava-store-" + appId);
      if (!tempDirectory.exists() && !tempDirectory.mkdirs()) {
        throw new IOException("无法创建临时目录: " + tempDirectory);
      }
      RequestExecutor<StoreImageResponse, String> executor = StoreMediaDownloadRequestExecutor.create(shopService,
        tempDirectory);
      rs = shopService.execute(executor, url, null);
    } catch (IOException e) {
      throw new WxErrorException(WxError.builder().errorMsg(e.getMessage()).build(), e);
    }
    if (rs == null) {
      rs = ResponseUtils.internalError(StoreImageResponse.class);
    }
    return rs;
  }

  @Override
  public AddressCodeResponse getAddressCode(Integer code) throws WxErrorException {
    if (code == null) {
      throw new IllegalArgumentException("addr_code不能为空");
    }
    JsonObject req = new JsonObject();
    req.addProperty("addr_code", code);
    String resJson = shopService.post(GET_ADDRESS_CODE, req.toString());
    return ResponseUtils.decode(resJson, AddressCodeResponse.class);
  }

  @Override
  public ShopH5UrlResponse getShopH5Url() throws WxErrorException {
    String resJson = shopService.post(GET_SHOP_H5URL, "{}");
    return ResponseUtils.decode(resJson, ShopH5UrlResponse.class);
  }

  @Override
  public ShopQrCodeResponse getShopQrCode(int qrcodeType) throws WxErrorException {
    JsonObject req = new JsonObject();
    req.addProperty("qrcode_type", qrcodeType);
    String resJson = shopService.post(GET_SHOP_QRCODE, req.toString());
    return ResponseUtils.decode(resJson, ShopQrCodeResponse.class);
  }

  @Override
  public ShopTagLinkResponse getShopTagLink() throws WxErrorException {
    String resJson = shopService.post(GET_SHOP_TAGLINK, "{}");
    return ResponseUtils.decode(resJson, ShopTagLinkResponse.class);
  }

  @Override
  public UploadImageV2Response uploadImgV2(int sceneType, String imgUrl) throws WxErrorException {
    String url = IMG_UPLOAD_V2_URL + "?scene_type=" + sceneType + "&upload_type=1";
    String payload = GsonHelper.buildJsonObject("img_url", imgUrl).toString();
    String json = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService), url, payload);
    return ResponseUtils.decode(json, UploadImageV2Response.class);
  }

  @Override
  public UploadImageV2Response uploadImgV2(int sceneType, File file) throws WxErrorException {
    String url = IMG_UPLOAD_V2_URL + "?scene_type=" + sceneType + "&upload_type=0";
    String json = shopService.executeWithoutLog(StoreFileUploadRequestExecutor.create(shopService), url, file);
    return ResponseUtils.decode(json, UploadImageV2Response.class);
  }

  @Override
  public VideoUploadInitResponse initVideoUpload(int sceneType, String fileType, long fileSize) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("scene_type", sceneType);
    request.addProperty("file_type", fileType);
    request.addProperty("file_size", fileSize);
    String json = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService), VIDEO_INIT_UPLOAD,
      request.toString());
    return ResponseUtils.decode(json, VideoUploadInitResponse.class);
  }

  @Override
  public VideoUploadPartResponse uploadVideoPart(String videoUploadKey, int partNum, byte[] media)
    throws WxErrorException {
    if (partNum < 1 || partNum > 10000 || media.length == 0 || media.length > 2 * 1024 * 1024) {
      throw new IllegalArgumentException("分块编号应为 1 至 10000，分块不能为空或超过 2 MB");
    }
    String url = VIDEO_UPLOAD_PART + "?video_upload_key=" + SensitiveRequestUtils.encodeQueryValue(videoUploadKey)
      + "&partnum=" + partNum;
    CommonUploadParam part = CommonUploadParam.fromBytes("media", "part-" + partNum, media);
    String json = shopService.executeWithoutLog(CommonUploadRequestExecutor.create(shopService), url, part);
    return ResponseUtils.decode(json, VideoUploadPartResponse.class);
  }

  @Override
  public WxStoreBaseResponse finishVideoUpload(String videoUploadKey, List<String> partShas) throws WxErrorException {
    if (partShas.isEmpty() || partShas.size() > 10000) {
      throw new IllegalArgumentException("分块数量应为 1 至 10000");
    }
    JsonArray parts = new JsonArray();
    for (String sha : partShas) {
      JsonObject part = new JsonObject();
      part.addProperty("partnum", parts.size() + 1);
      part.addProperty("part_sha", sha);
      parts.add(part);
    }
    JsonObject request = new JsonObject();
    request.addProperty("video_upload_key", videoUploadKey);
    request.add("finish_parts", parts);
    String json = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService), VIDEO_FINISH_UPLOAD,
      request.toString());
    return ResponseUtils.decode(json, WxStoreBaseResponse.class);
  }

  @Override
  public VideoPlayInfoResponse getVideoPlayInfo(String videoUploadKey) throws WxErrorException {
    String query = "video_upload_key=" + SensitiveRequestUtils.encodeQueryValue(videoUploadKey);
    String json = shopService.executeWithoutLog(SimpleGetRequestExecutor.create(shopService), VIDEO_GET_PLAY_INFO, query);
    return ResponseUtils.decode(json, VideoPlayInfoResponse.class);
  }

  @Override
  public ApiDomainIpResponse getApiDomainIp() throws WxErrorException {
    String response = shopService.executeWithoutLog(SimpleGetRequestExecutor.create(shopService),
      GET_API_DOMAIN_IP, null);
    return ResponseUtils.decode(response, ApiDomainIpResponse.class);
  }

  @Override
  public WxStoreBaseResponse clearApiQuota(String cgiPath) throws WxErrorException {
    String body = GsonHelper.buildJsonObject("cgi_path", cgiPath).toString();
    String response = shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      CLEAR_API_QUOTA, body);
    return ResponseUtils.decode(response, WxStoreBaseResponse.class);
  }

  @Override
  public ApiQuotaResponse getApiQuota(String cgiPath) throws WxErrorException {
    if (StringUtils.isBlank(cgiPath) || !cgiPath.startsWith("/")
      || cgiPath.contains("://") || cgiPath.contains("?")) {
      throw new IllegalArgumentException("cgiPath必须以'/'开头且不能包含域名或查询参数");
    }
    String body = JsonUtils.encode(Collections.singletonMap("cgi_path", cgiPath));
    return shopService.postSensitive(GET_API_QUOTA, body, ApiQuotaResponse.class);
  }

  @Override
  public RidInfoResponse getRidInfo(String rid) throws WxErrorException {
    if (StringUtils.isBlank(rid)) {
      throw new IllegalArgumentException("rid不能为空");
    }
    String body = JsonUtils.encode(Collections.singletonMap("rid", rid));
    return shopService.postSensitive(GET_RID_INFO, body, RidInfoResponse.class);
  }

  @Override
  public WxStoreBaseResponse clearQuota() throws WxErrorException {
    String appid = shopService.getConfig() != null ? shopService.getConfig().getAppid() : null;
    return clearQuota(appid);
  }

  @Override
  public WxStoreBaseResponse clearQuota(String appid) throws WxErrorException {
    if (StringUtils.isBlank(appid)) {
      throw new IllegalArgumentException("appid不能为空");
    }
    String body = JsonUtils.encode(Collections.singletonMap("appid", appid));
    return shopService.postSensitive(CLEAR_QUOTA, body, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse clearQuotaByAppSecret() throws WxErrorException {
    String appid = shopService.getConfig() != null ? shopService.getConfig().getAppid() : null;
    String secret = shopService.getConfig() != null ? shopService.getConfig().getSecret() : null;
    return clearQuotaByAppSecret(appid, secret);
  }

  @Override
  public WxStoreBaseResponse clearQuotaByAppSecret(String appid, String appsecret) throws WxErrorException {
    if (StringUtils.isBlank(appid) || StringUtils.isBlank(appsecret)) {
      throw new IllegalArgumentException("appid与appsecret不能为空");
    }
    Map<String, String> payload = new LinkedHashMap<>(2);
    payload.put("appid", appid);
    payload.put("appsecret", appsecret);
    return shopService.postWithoutTokenSensitive(CLEAR_QUOTA_BY_APPSECRET,
      JsonUtils.encode(payload), WxStoreBaseResponse.class);
  }

  @Override
  public CallbackCheckResponse checkCallback(CallbackCheckParam param) throws WxErrorException {
    if (param == null
      || (!"dns".equals(param.getAction()) && !"ping".equals(param.getAction()) && !"all".equals(param.getAction()))
      || (!"CHINANET".equals(param.getCheckOperator()) && !"UNICOM".equals(param.getCheckOperator())
      && !"CAP".equals(param.getCheckOperator()) && !"DEFAULT".equals(param.getCheckOperator()))) {
      throw new IllegalArgumentException("action必须为dns/ping/all且checkOperator必须为CHINANET/UNICOM/CAP/DEFAULT");
    }
    return shopService.postSensitive(CALLBACK_CHECK, JsonUtils.encode(param), CallbackCheckResponse.class);
  }

  @Override
  public ApiDomainIpResponse getCallbackIp() throws WxErrorException {
    try {
      String response = shopService.executeWithoutLog(SimpleGetRequestExecutor.create(shopService),
        GET_CALLBACK_IP, null);
      ApiDomainIpResponse decoded = JsonUtils.decodeWithoutLog(response, ApiDomainIpResponse.class);
      return decoded == null ? ResponseUtils.internalError(ApiDomainIpResponse.class) : decoded;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WecomIdResponse getWecomId(WecomIdParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getCorpId())) {
      throw new IllegalArgumentException("param与corpId不能为空");
    }
    return shopService.postSensitive(GET_WECOM_ID_URL, JsonUtils.encode(param), WecomIdResponse.class);
  }

  @Override
  public OpenDownloadUrlResponse getOpenDownloadUrl(OpenDownloadUrlParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getOpenid()) || StringUtils.isBlank(param.getOrderId())) {
      throw new IllegalArgumentException("param、openid与orderId不能为空");
    }
    return shopService.postSensitive(GET_DOWNLOAD_URL, JsonUtils.encode(param), OpenDownloadUrlResponse.class);
  }

  @Override
  public OpenUploadResponse uploadOpenFile(String openid, File file) throws WxErrorException {
    if (StringUtils.isBlank(openid) || file == null || !file.isFile() || file.length() == 0L) {
      throw new IllegalArgumentException("openid不能为空且file必须为非空有效文件");
    }
    long maxBytes = 50L * 1024 * 1024;
    if (file.length() > maxBytes) {
      throw new IllegalArgumentException("上传文件大小不能超过50MB");
    }
    byte[] bytes;
    try (InputStream in = Files.newInputStream(file.toPath());
         ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      byte[] buf = new byte[8192];
      int n;
      long total = 0L;
      while ((n = in.read(buf)) != -1) {
        total += n;
        if (total > maxBytes) {
          throw new IllegalArgumentException("上传文件大小不能超过50MB");
        }
        out.write(buf, 0, n);
      }
      bytes = out.toByteArray();
    } catch (IOException e) {
      throw new WxErrorException(WxError.builder().errorMsg("读取上传文件失败").build(), e);
    }
    if (bytes.length == 0) {
      throw new IllegalArgumentException("上传文件内容不能为空");
    }
    return uploadOpenFile(openid, file.getName(), bytes);
  }

  @Override
  public OpenUploadResponse uploadOpenFile(String openid, String fileName, byte[] fileBytes)
    throws WxErrorException {
    long maxBytes = 50L * 1024 * 1024;
    if (StringUtils.isBlank(openid) || StringUtils.isBlank(fileName)
      || fileBytes == null || fileBytes.length == 0 || fileBytes.length > maxBytes) {
      throw new IllegalArgumentException("openid、fileName不能为空且fileBytes必须在1B到50MB之间");
    }
    String url = UPLOAD_URL + "?upload_type=0&openid=" + SensitiveRequestUtils.encodeQueryValue(openid);
    CommonUploadParam param = CommonUploadParam.fromBytes("file", fileName, fileBytes);
    try {
      String json = shopService.executeWithoutLog(CommonUploadRequestExecutor.create(shopService), url, param);
      OpenUploadResponse decoded = JsonUtils.decodeWithoutLog(json, OpenUploadResponse.class);
      return decoded == null ? ResponseUtils.internalError(OpenUploadResponse.class) : decoded;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public OpenUploadResponse uploadOpenFileByUrl(String openid, String fileUrl) throws WxErrorException {
    if (StringUtils.isBlank(openid) || StringUtils.isBlank(fileUrl)) {
      throw new IllegalArgumentException("openid与fileUrl不能为空");
    }
    String url = UPLOAD_URL + "?upload_type=1";
    Map<String, String> payload = new LinkedHashMap<>(2);
    payload.put("openid", openid);
    payload.put("file_url", fileUrl);
    return shopService.postSensitive(url, JsonUtils.encode(payload), OpenUploadResponse.class);
  }
}
