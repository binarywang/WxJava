package me.chanjar.weixin.mp.api.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.service.WxImgProcService;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcAiCropResult;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcQrCodeResult;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcSuperResolutionResult;
import me.chanjar.weixin.common.requestexecuter.ocr.OcrDiscernRequestExecutor;
import org.apache.commons.lang3.StringUtils;

import java.io.File;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.ImgProc.AI_CROP;
import static me.chanjar.weixin.mp.enums.WxMpApiUrl.ImgProc.FILE_AI_CROP;
import static me.chanjar.weixin.mp.enums.WxMpApiUrl.ImgProc.FILE_QRCODE;
import static me.chanjar.weixin.mp.enums.WxMpApiUrl.ImgProc.FILE_SUPER_RESOLUTION;
import static me.chanjar.weixin.mp.enums.WxMpApiUrl.ImgProc.QRCODE;
import static me.chanjar.weixin.mp.enums.WxMpApiUrl.ImgProc.SUPER_RESOLUTION;

/**
 * 图像处理接口实现.
 * @author Theo Nie
 */
@RequiredArgsConstructor
public class WxMpImgProcServiceImpl implements WxImgProcService {
  private final WxMpService wxMpService;

  @Override
  public WxImgProcQrCodeResult qrCode(String imgUrl) throws WxErrorException {
    if (StringUtils.isBlank(imgUrl)) {
      throw new IllegalArgumentException("imgUrl 不能为空");
    }
    String url = String.format(QRCODE.getUrl(this.wxMpService.getWxMpConfigStorage()),
      SensitiveRequestUtils.encodeQueryValue(imgUrl));
    String result = this.wxMpService.post(url, "");
    return WxImgProcQrCodeResult.fromJson(result);
  }

  @Override
  public WxImgProcQrCodeResult qrCode(File imgFile) throws WxErrorException {
    if (imgFile == null || !imgFile.isFile()) {
      throw new IllegalArgumentException("图片文件不能为空");
    }
    String result = this.wxMpService.execute(OcrDiscernRequestExecutor.create(this.wxMpService.getRequestHttp()),
      FILE_QRCODE.getUrl(this.wxMpService.getWxMpConfigStorage()), imgFile);
    return WxImgProcQrCodeResult.fromJson(result);
  }

  @Override
  public WxImgProcSuperResolutionResult superResolution(String imgUrl) throws WxErrorException {
    if (StringUtils.isBlank(imgUrl)) {
      throw new IllegalArgumentException("imgUrl 不能为空");
    }
    String url = String.format(SUPER_RESOLUTION.getUrl(this.wxMpService.getWxMpConfigStorage()),
      SensitiveRequestUtils.encodeQueryValue(imgUrl));
    final String result = this.wxMpService.post(url, "");
    return WxImgProcSuperResolutionResult.fromJson(result);
  }

  @Override
  public WxImgProcSuperResolutionResult superResolution(File imgFile) throws WxErrorException {
    if (imgFile == null || !imgFile.isFile()) {
      throw new IllegalArgumentException("图片文件不能为空");
    }
    String result = this.wxMpService.execute(OcrDiscernRequestExecutor.create(this.wxMpService.getRequestHttp()),
      FILE_SUPER_RESOLUTION.getUrl(this.wxMpService.getWxMpConfigStorage()), imgFile);
    return WxImgProcSuperResolutionResult.fromJson(result);
  }

  @Override
  public WxImgProcAiCropResult aiCrop(String imgUrl) throws WxErrorException {
    return this.aiCrop(imgUrl, "");
  }

  @Override
  public WxImgProcAiCropResult aiCrop(String imgUrl, String ratios) throws WxErrorException {
    if (StringUtils.isBlank(imgUrl)) {
      throw new IllegalArgumentException("imgUrl 不能为空");
    }
    String encodedRatios = SensitiveRequestUtils.encodeQueryValue(StringUtils.defaultString(ratios));
    String url = String.format(AI_CROP.getUrl(this.wxMpService.getWxMpConfigStorage()),
      SensitiveRequestUtils.encodeQueryValue(imgUrl), encodedRatios);
    final String result = this.wxMpService.post(url, "");
    return WxImgProcAiCropResult.fromJson(result);
  }

  @Override
  public WxImgProcAiCropResult aiCrop(File imgFile) throws WxErrorException {
    return this.aiCrop(imgFile, "");
  }

  @Override
  public WxImgProcAiCropResult aiCrop(File imgFile, String ratios) throws WxErrorException {
    if (imgFile == null || !imgFile.isFile()) {
      throw new IllegalArgumentException("图片文件不能为空");
    }
    String encodedRatios = SensitiveRequestUtils.encodeQueryValue(StringUtils.defaultString(ratios));
    String result = this.wxMpService.execute(OcrDiscernRequestExecutor.create(this.wxMpService.getRequestHttp()),
      String.format(FILE_AI_CROP.getUrl(this.wxMpService.getWxMpConfigStorage()), encodedRatios), imgFile);
    return WxImgProcAiCropResult.fromJson(result);
  }
}
