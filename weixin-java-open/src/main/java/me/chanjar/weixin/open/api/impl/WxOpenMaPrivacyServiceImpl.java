package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenMaPrivacyService;
import me.chanjar.weixin.open.bean.ma.privacy.*;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信第三方平台 小程序用户隐私保护指引接口
 * https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/2.0/api/privacy_config/set_privacy_setting.html
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 */
@AllArgsConstructor
public class WxOpenMaPrivacyServiceImpl implements WxOpenMaPrivacyService {
  private static final int MAX_PRIVACY_FILE_BYTES = 100 * 1024;

  private final WxMaService wxMaService;


  @Override
  public GetPrivacySettingResult getPrivacySetting(Integer privacyVer) throws WxErrorException {
    if (privacyVer != null && privacyVer != 1 && privacyVer != 2) {
      throw new IllegalArgumentException("privacy_ver 只能为 1（现网版本）或 2（开发版）");
    }
    Map<String, Object> params = new HashMap<>(1);
    if (privacyVer != null) {
      params.put("privacy_ver", privacyVer);
    }
    try {
      String json = wxMaService.post(OPEN_GET_PRIVACY_SETTING, params);
      return WxOpenGsonBuilder.create().fromJson(json, GetPrivacySettingResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void setPrivacySetting(SetPrivacySetting dto) throws WxErrorException {
    if (dto == null) {
      throw new IllegalArgumentException("setPrivacySetting 参数不能为空");
    }
    try {
      wxMaService.post(OPEN_SET_PRIVACY_SETTING, dto);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public UploadPrivacyFileResult uploadPrivacyFile(String content) throws WxErrorException {
    if (StringUtils.isBlank(content)) {
      throw new IllegalArgumentException("隐私保护指引内容不能为空");
    }
    byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
    if (bytes.length > MAX_PRIVACY_FILE_BYTES) {
      throw new IllegalArgumentException("隐私保护指引文件大小不能超过 100KB");
    }
    try {
      String json = wxMaService.upload(OPEN_UPLOAD_PRIVACY_FILE,
        CommonUploadParam.fromBytes("file", "privacy.txt", bytes));
      return WxOpenGsonBuilder.create().fromJson(json, UploadPrivacyFileResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public GetPrivacyInterfaceResult getPrivacyInterface() throws WxErrorException {
    try {
      String json = wxMaService.get(GET_PRIVATE_INTERFACE, "");
      return WxOpenGsonBuilder.create().fromJson(json, GetPrivacyInterfaceResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public ApplyPrivacyInterfaceResult applyPrivacyInterface(ApplyPrivacyInterface dto) throws WxErrorException {
    if (dto == null || StringUtils.isBlank(dto.getApiName())) {
      throw new IllegalArgumentException("申请的 api_name 不能为空");
    }
    try {
      String json = wxMaService.post(APPLY_PRIVATE_INTERFACE, dto);
      return WxOpenGsonBuilder.create().fromJson(json, ApplyPrivacyInterfaceResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
