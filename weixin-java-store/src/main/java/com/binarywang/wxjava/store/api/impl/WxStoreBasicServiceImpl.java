package com.binarywang.wxjava.store.api.impl;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.CLEAR_API_QUOTA;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_ADDRESS_CODE;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Basics.GET_API_DOMAIN_IP;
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

import com.binarywang.wxjava.store.bean.base.ApiDomainIpResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.File;
import java.util.List;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreBasicService;
import com.binarywang.wxjava.store.bean.address.AddressCodeResponse;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.image.StoreImageInfo;
import com.binarywang.wxjava.store.bean.image.UploadImageV2Response;
import com.binarywang.wxjava.store.bean.image.StoreImageResponse;
import com.binarywang.wxjava.store.bean.image.QualificationFileResponse;
import com.binarywang.wxjava.store.bean.image.UploadImageResponse;
import com.binarywang.wxjava.store.bean.shop.ShopH5UrlResponse;
import com.binarywang.wxjava.store.bean.shop.ShopInfoResponse;
import com.binarywang.wxjava.store.bean.shop.ShopQrCodeResponse;
import com.binarywang.wxjava.store.bean.shop.ShopTagLinkResponse;
import com.binarywang.wxjava.store.bean.video.VideoPlayInfoResponse;
import com.binarywang.wxjava.store.bean.video.VideoUploadInitResponse;
import com.binarywang.wxjava.store.bean.video.VideoUploadPartResponse;
import com.binarywang.wxjava.store.executor.StoreFileUploadRequestExecutor;
import com.binarywang.wxjava.store.executor.StoreMediaDownloadRequestExecutor;
import com.binarywang.wxjava.store.util.ResponseUtils;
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
    String url = IMG_UPLOAD_URL + "?upload_type=1&resp_type=" + respType;
    String reqJson = GsonHelper.buildJsonObject("img_url", String.valueOf(imgUrl)).toString();
    String resJson = shopService.post(url, reqJson);
    UploadImageResponse response = ResponseUtils.decode(resJson, UploadImageResponse.class);
    return response.getImgInfo();
  }

  @Override
  public StoreImageInfo uploadImg(int respType, File file, int height, int width) throws WxErrorException {
    String url = IMG_UPLOAD_URL + "?upload_type=0&resp_type=" + respType + "&height=" + height + "&width=" + width;
    RequestExecutor<String, File> executor = StoreFileUploadRequestExecutor.create(shopService);
    String resJson = shopService.execute(executor, url, file);
    UploadImageResponse response = ResponseUtils.decode(resJson, UploadImageResponse.class);
    return response.getImgInfo();
  }

  @Override
  public QualificationFileResponse uploadQualificationFile(File file) throws WxErrorException {
    RequestExecutor<String, File> executor = StoreFileUploadRequestExecutor.create(shopService);
    String resJson = shopService.execute(executor, UPLOAD_QUALIFICATION_FILE, file);
    return ResponseUtils.decode(resJson, QualificationFileResponse.class);
  }

  @Override
  public StoreImageResponse getImg(String mediaId) throws WxErrorException {
    String appId = shopService.getConfig().getAppid();
    StoreImageResponse rs;
    try {
      String url = GET_IMG_URL + "?media_id=" + mediaId;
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
}
