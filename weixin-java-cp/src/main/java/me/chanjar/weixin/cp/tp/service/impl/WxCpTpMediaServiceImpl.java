package me.chanjar.weixin.cp.tp.service.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.fs.FileUtils;
import me.chanjar.weixin.common.util.http.MediaUploadRequestExecutor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.tp.service.WxCpTpMediaService;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Media.IMG_UPLOAD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Media.MEDIA_UPLOAD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.SERVICE_MEDIA_UPLOAD;

/**
 * <pre>
 * 媒体管理接口.
 * Created by Binary Wang on 2017-6-25.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxCpTpMediaServiceImpl implements WxCpTpMediaService {
  private final WxCpTpService mainService;

  @Override
  public WxMediaUploadResult upload(String mediaType, String fileType, InputStream inputStream, String corpId)
    throws WxErrorException, IOException {
    File tmpFile = FileUtils.createTmpFile(inputStream, UUID.randomUUID().toString(), fileType);
    try {
      return this.upload(mediaType, tmpFile, corpId);
    } finally {
      tmpFile.delete();
    }
  }

  @Override
  public WxMediaUploadResult upload(String mediaType, File file, String corpId) throws WxErrorException {
    return this.mainService.execute(MediaUploadRequestExecutor.create(this.mainService.getRequestHttp()),
      mainService.getWxCpTpConfigStorage().getApiUrl(MEDIA_UPLOAD + mediaType) + "&access_token=" + mainService.getWxCpTpConfigStorage().getAccessToken(corpId), file);
  }

  @Override
  public String uploadImg(File file, String corpId) throws WxErrorException {
    String url = mainService.getWxCpTpConfigStorage().getApiUrl(IMG_UPLOAD);
    url += "?access_token=" + mainService.getWxCpTpConfigStorage().getAccessToken(corpId);
    return this.mainService.execute(MediaUploadRequestExecutor.create(this.mainService.getRequestHttp()), url, file)
      .getUrl();
  }

  @Override
  public WxMediaUploadResult uploadByProvider(String mediaType, Integer attachmentType, File file)
    throws WxErrorException {
    if (StringUtils.isBlank(mediaType)) {
      throw new IllegalArgumentException("mediaType 不能为空");
    }
    if (attachmentType != null && attachmentType <= 0) {
      throw new IllegalArgumentException("attachmentType 必须为正整数");
    }
    if (file == null || !file.isFile() || file.length() <= 5L) {
      throw new IllegalArgumentException("上传文件不能为空且大小必须大于 5 个字节");
    }
    String providerToken;
    try {
      providerToken = mainService.getWxCpProviderToken();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
    if (StringUtils.isBlank(providerToken)) {
      throw new WxErrorException("服务商 provider_access_token 不能为空");
    }
    StringBuilder url = new StringBuilder(mainService.getWxCpTpConfigStorage().getApiUrl(SERVICE_MEDIA_UPLOAD))
      .append("?provider_access_token=").append(SensitiveRequestUtils.encodeQueryValue(providerToken))
      .append("&type=").append(SensitiveRequestUtils.encodeQueryValue(mediaType));
    if (attachmentType != null) {
      url.append("&attachment_type=").append(attachmentType);
    }
    try {
      return this.mainService.execute(MediaUploadRequestExecutor.create(this.mainService.getRequestHttp()),
        url.toString(), file, true);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMediaUploadResult uploadByProvider(String mediaType, Integer attachmentType, String fileType,
                                              InputStream inputStream) throws WxErrorException, IOException {
    if (inputStream == null || StringUtils.isBlank(fileType)) {
      throw new IllegalArgumentException("fileType 和 inputStream 不能为空");
    }
    File tmpFile = FileUtils.createTmpFile(inputStream, UUID.randomUUID().toString(), fileType);
    try {
      return this.uploadByProvider(mediaType, attachmentType, tmpFile);
    } finally {
      tmpFile.delete();
    }
  }
}
