package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaMediaService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.fs.FileUtils;
import me.chanjar.weixin.common.util.http.BaseMediaDownloadRequestExecutor;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Media.MEDIA_GET_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Media.MEDIA_UPLOAD_URL;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxMaMediaServiceImpl implements WxMaMediaService {
  private final WxMaService wxMaService;

  @Override
  public WxMediaUploadResult uploadMedia(String mediaType, String fileType, InputStream inputStream) throws WxErrorException {
    if (StringUtils.isAnyBlank(mediaType, fileType) || inputStream == null) {
      throw new WxErrorException("mediaType, fileType and inputStream cannot be blank or null");
    }
    File tmpFile = null;
    try {
      tmpFile = FileUtils.createTmpFile(inputStream, UUID.randomUUID().toString(), fileType);
      return this.uploadMedia(mediaType, tmpFile);
    } catch (IOException e) {
      throw new WxErrorException(WxError.builder().errorMsg(e.getMessage()).build(), e);
    } finally {
      if (tmpFile != null) {
        tmpFile.delete();
      }
    }
  }

  @Override
  public WxMediaUploadResult uploadMedia(String mediaType, File file) throws WxErrorException {
    if (StringUtils.isBlank(mediaType) || file == null) {
      throw new WxErrorException("mediaType and file cannot be blank or null");
    }
    String url = String.format(MEDIA_UPLOAD_URL, SensitiveRequestUtils.encodeQueryValue(mediaType));
    String result = wxMaService.upload(url, CommonUploadParam.fromFile("media", file));
    return WxMediaUploadResult.fromJson(result);
  }

  @Override
  public File getMedia(String mediaId) throws WxErrorException {
    if (StringUtils.isBlank(mediaId)) {
      throw new WxErrorException("mediaId cannot be blank");
    }
    try {
      RequestExecutor<File, String> executor = BaseMediaDownloadRequestExecutor
        .create(this.wxMaService.getRequestHttp(), FileUtils.getTmpDir());
      return this.wxMaService.execute(executor, MEDIA_GET_URL,
        "media_id=" + SensitiveRequestUtils.encodeQueryValue(mediaId));
    } catch (IOException e) {
      throw new WxErrorException(WxError.builder().errorMsg(e.getMessage()).build(), e);
    }
  }

}
