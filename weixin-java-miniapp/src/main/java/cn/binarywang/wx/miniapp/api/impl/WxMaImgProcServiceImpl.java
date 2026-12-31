package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcAiCropResult;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcQrCodeResult;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcSuperResolutionResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.requestexecuter.ocr.OcrDiscernRequestExecutor;
import me.chanjar.weixin.common.service.WxImgProcService;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ImgProc.*;


/**
 * 图像处理接口实现.
 *
 * @author Theo Nie
 */
@RequiredArgsConstructor
public class WxMaImgProcServiceImpl implements WxImgProcService {
  private final WxMaService service;

  @Override
  public WxImgProcQrCodeResult qrCode(String imgUrl) throws WxErrorException {
    return WxImgProcQrCodeResult.fromJson(postByImgUrl(String.format(QRCODE, encodeImgUrl(imgUrl))));
  }

  @Override
  public WxImgProcQrCodeResult qrCode(File imgFile) throws WxErrorException {
    return WxImgProcQrCodeResult.fromJson(executeByImgFile(FILE_QRCODE, imgFile));
  }

  @Override
  public WxImgProcSuperResolutionResult superResolution(String imgUrl) throws WxErrorException {
    if (StringUtils.isBlank(imgUrl)) {
      throw new WxErrorException("图像处理图片地址 imgUrl 不能为空");
    }
    try {
      String encodedUrl = URLEncoder.encode(imgUrl, StandardCharsets.UTF_8.name());
      final String result = this.service.get(String.format(SUPER_RESOLUTION, encodedUrl), null);
      return WxImgProcSuperResolutionResult.fromJson(result);
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxImgProcSuperResolutionResult superResolution(File imgFile) throws WxErrorException {
    return WxImgProcSuperResolutionResult.fromJson(executeByImgFile(FILE_SUPER_RESOLUTION, imgFile));
  }

  @Override
  public WxImgProcAiCropResult aiCrop(String imgUrl) throws WxErrorException {
    return this.aiCrop(imgUrl, "");
  }

  @Override
  public WxImgProcAiCropResult aiCrop(String imgUrl, String ratios) throws WxErrorException {
    String encodedImgUrl = encodeImgUrl(imgUrl);
    String encodedRatios = encodeOptionalParam(ratios);
    return WxImgProcAiCropResult.fromJson(postByImgUrl(String.format(AI_CROP, encodedImgUrl, encodedRatios)));
  }

  @Override
  public WxImgProcAiCropResult aiCrop(File imgFile) throws WxErrorException {
    return this.aiCrop(imgFile, "");
  }

  @Override
  public WxImgProcAiCropResult aiCrop(File imgFile, String ratios) throws WxErrorException {
    String encodedRatios = encodeOptionalParam(ratios);
    return WxImgProcAiCropResult.fromJson(executeByImgFile(String.format(FILE_AI_CROP, encodedRatios), imgFile));
  }

  private String encodeImgUrl(String imgUrl) throws WxErrorException {
    if (StringUtils.isBlank(imgUrl)) {
      throw new WxErrorException("图像处理图片地址 imgUrl 不能为空");
    }
    try {
      return URLEncoder.encode(imgUrl, StandardCharsets.UTF_8.name());
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }

  private String encodeOptionalParam(String value) {
    if (StringUtils.isEmpty(value)) {
      return "";
    }
    try {
      return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    }
  }

  private String postByImgUrl(String url) throws WxErrorException {
    try {
      return this.service.post(url, "");
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String executeByImgFile(String url, File imgFile) throws WxErrorException {
    if (imgFile == null) {
      throw new WxErrorException("图像处理图片文件 imgFile 不能为空");
    }
    try {
      return this.service.execute(OcrDiscernRequestExecutor.create(this.service.getRequestHttp()), url, imgFile);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
