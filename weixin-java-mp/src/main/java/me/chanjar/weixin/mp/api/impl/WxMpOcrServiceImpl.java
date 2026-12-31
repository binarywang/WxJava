package me.chanjar.weixin.mp.api.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.service.WxOcrService;
import me.chanjar.weixin.common.bean.ocr.*;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.requestexecuter.ocr.OcrDiscernRequestExecutor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.apache.commons.lang3.StringUtils;

import java.io.File;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Ocr.*;

/**
 * ocr 接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2019-06-22
 */
@RequiredArgsConstructor
public class WxMpOcrServiceImpl implements WxOcrService {
  private final WxMpService mainService;

  @Override
  public WxOcrIdCardResult idCard(String imgUrl) throws WxErrorException {
    return WxOcrIdCardResult.fromJson(this.postOcrUrl(IDCARD, imgUrl));
  }

  @Override
  public WxOcrIdCardResult idCard(File imgFile) throws WxErrorException {
    return WxOcrIdCardResult.fromJson(this.executeOcrFile(FILEIDCARD, imgFile));
  }

  @Override
  public WxOcrBankCardResult bankCard(String imgUrl) throws WxErrorException {
    return WxOcrBankCardResult.fromJson(this.postOcrUrl(BANK_CARD, imgUrl));
  }

  @Override
  public WxOcrBankCardResult bankCard(File imgFile) throws WxErrorException {
    return WxOcrBankCardResult.fromJson(this.executeOcrFile(FILE_BANK_CARD, imgFile));
  }

  @Override
  public WxOcrDrivingResult driving(String imgUrl) throws WxErrorException {
    return WxOcrDrivingResult.fromJson(this.postOcrUrl(DRIVING, imgUrl));
  }

  @Override
  public WxOcrDrivingResult driving(File imgFile) throws WxErrorException {
    return WxOcrDrivingResult.fromJson(this.executeOcrFile(FILE_DRIVING, imgFile));
  }

  @Override
  public WxOcrDrivingLicenseResult drivingLicense(String imgUrl) throws WxErrorException {
    return WxOcrDrivingLicenseResult.fromJson(this.postOcrUrl(DRIVING_LICENSE, imgUrl));
  }

  @Override
  public WxOcrDrivingLicenseResult drivingLicense(File imgFile) throws WxErrorException {
    return WxOcrDrivingLicenseResult.fromJson(this.executeOcrFile(FILE_DRIVING_LICENSE, imgFile));
  }

  @Override
  public WxOcrBizLicenseResult bizLicense(String imgUrl) throws WxErrorException {
    return WxOcrBizLicenseResult.fromJson(this.postOcrUrl(BIZ_LICENSE, imgUrl));
  }

  @Override
  public WxOcrBizLicenseResult bizLicense(File imgFile) throws WxErrorException {
    return WxOcrBizLicenseResult.fromJson(this.executeOcrFile(FILE_BIZ_LICENSE, imgFile));
  }

  @Override
  public WxOcrCommResult comm(String imgUrl) throws WxErrorException {
    return WxOcrCommResult.fromJson(this.postOcrUrl(COMM, imgUrl));
  }

  @Override
  public WxOcrCommResult comm(File imgFile) throws WxErrorException {
    return WxOcrCommResult.fromJson(this.executeOcrFile(FILE_COMM, imgFile));
  }

  @Override
  public WxOcrMenuResult menu(String imgUrl) throws WxErrorException {
    return WxOcrMenuResult.fromJson(this.postOcrUrl(MENU, imgUrl));
  }

  @Override
  public WxOcrMenuResult menu(File imgFile) throws WxErrorException {
    return WxOcrMenuResult.fromJson(this.executeOcrFile(FILE_MENU, imgFile));
  }

  private String postOcrUrl(WxMpApiUrl apiUrl, String imgUrl) throws WxErrorException {
    if (StringUtils.isBlank(imgUrl)) {
      throw new IllegalArgumentException("imgUrl 不能为空");
    }
    try {
      String url = String.format(apiUrl.getUrl(this.mainService.getWxMpConfigStorage()),
        SensitiveRequestUtils.encodeQueryValue(imgUrl));
      return this.mainService.post(url, (String) null);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String executeOcrFile(WxMpApiUrl apiUrl, File imgFile) throws WxErrorException {
    if (imgFile == null || !imgFile.isFile()) {
      throw new IllegalArgumentException("待识别图片文件不能为空");
    }
    try {
      return this.mainService.execute(OcrDiscernRequestExecutor.create(this.mainService.getRequestHttp()),
        apiUrl.getUrl(this.mainService.getWxMpConfigStorage()), imgFile);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
