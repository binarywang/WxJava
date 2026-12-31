package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.ocr.*;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.requestexecuter.ocr.OcrDiscernRequestExecutor;
import me.chanjar.weixin.common.service.WxOcrService;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Ocr.*;

/**
 * ocr 接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2019-06-22
 */
@RequiredArgsConstructor
public class WxMaOcrServiceImpl implements WxOcrService {

  private final WxMaService service;

  @Override
  public WxOcrIdCardResult idCard(String imgUrl) throws WxErrorException {
    return WxOcrIdCardResult.fromJson(postByImgUrl(IDCARD, imgUrl));
  }

  @Override
  public WxOcrIdCardResult idCard(File imgFile) throws WxErrorException {
    return WxOcrIdCardResult.fromJson(executeByImgFile(FILEIDCARD, imgFile));
  }

  @Override
  public WxOcrBankCardResult bankCard(String imgUrl) throws WxErrorException {
    return WxOcrBankCardResult.fromJson(postByImgUrl(BANK_CARD, imgUrl));
  }

  @Override
  public WxOcrBankCardResult bankCard(File imgFile) throws WxErrorException {
    return WxOcrBankCardResult.fromJson(executeByImgFile(FILE_BANK_CARD, imgFile));
  }

  @Override
  public WxOcrDrivingResult driving(String imgUrl) throws WxErrorException {
    return WxOcrDrivingResult.fromJson(postByImgUrl(DRIVING, imgUrl));
  }

  @Override
  public WxOcrDrivingResult driving(File imgFile) throws WxErrorException {
    return WxOcrDrivingResult.fromJson(executeByImgFile(FILE_DRIVING, imgFile));
  }

  @Override
  public WxOcrDrivingLicenseResult drivingLicense(String imgUrl) throws WxErrorException {
    return WxOcrDrivingLicenseResult.fromJson(postByImgUrl(DRIVING_LICENSE, imgUrl));
  }

  @Override
  public WxOcrDrivingLicenseResult drivingLicense(File imgFile) throws WxErrorException {
    return WxOcrDrivingLicenseResult.fromJson(executeByImgFile(FILE_DRIVING_LICENSE, imgFile));
  }

  @Override
  public WxOcrBizLicenseResult bizLicense(String imgUrl) throws WxErrorException {
    return WxOcrBizLicenseResult.fromJson(postByImgUrl(BIZ_LICENSE, imgUrl));
  }

  @Override
  public WxOcrBizLicenseResult bizLicense(File imgFile) throws WxErrorException {
    return WxOcrBizLicenseResult.fromJson(executeByImgFile(FILE_BIZ_LICENSE, imgFile));
  }

  @Override
  public WxOcrCommResult comm(String imgUrl) throws WxErrorException {
    return WxOcrCommResult.fromJson(postByImgUrl(COMM, imgUrl));
  }

  @Override
  public WxOcrCommResult comm(File imgFile) throws WxErrorException {
    return WxOcrCommResult.fromJson(executeByImgFile(FILE_COMM, imgFile));
  }

  @Override
  public WxOcrMenuResult menu(String imgUrl) throws WxErrorException {
    return WxOcrMenuResult.fromJson(postByImgUrl(MENU, imgUrl));
  }

  @Override
  public WxOcrMenuResult menu(File imgFile) throws WxErrorException {
    return WxOcrMenuResult.fromJson(executeByImgFile(FILE_MENU, imgFile));
  }

  private String postByImgUrl(String urlTemplate, String imgUrl) throws WxErrorException {
    if (StringUtils.isBlank(imgUrl)) {
      throw new WxErrorException("OCR 图片地址 imgUrl 不能为空");
    }
    try {
      String encodedUrl = URLEncoder.encode(imgUrl, StandardCharsets.UTF_8.name());
      return this.service.post(String.format(urlTemplate, encodedUrl), (String) null);
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException(e);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String executeByImgFile(String url, File imgFile) throws WxErrorException {
    if (imgFile == null) {
      throw new WxErrorException("OCR 图片文件 imgFile 不能为空");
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
