package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import me.chanjar.weixin.common.bean.CommonUploadData;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenMaAuthService;
import me.chanjar.weixin.open.bean.auth.*;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;

/**
 * 微信第三方平台 小程序认证接口 (年审)
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 * Created on 2024/01/11
 */
public class WxOpenMaAuthServiceImpl implements WxOpenMaAuthService {

  private final WxMaService wxMaService;

  public WxOpenMaAuthServiceImpl(WxMaService wxMaService) {
    this.wxMaService = wxMaService;
  }

  @Override
  public MaAuthSubmitResult submit(MaAuthSubmitParam param) throws WxErrorException {
    if (param == null || param.getAuthData() == null) {
      throw new IllegalArgumentException("submit 认证请求参数不能为空");
    }
    try {
      String response = wxMaService.post(OPEN_MA_AUTH_SUBMIT, param);
      return WxMaGsonBuilder.create().fromJson(response, MaAuthSubmitResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public MaAuthQueryResult query(String taskId) throws WxErrorException {
    if (StringUtils.isBlank(taskId)) {
      throw new IllegalArgumentException("taskId 不能为空");
    }
    try {
      String response = wxMaService.post(OPEN_MA_AUTH_QUERY, Collections.singletonMap("taskid", taskId));
      return WxMaGsonBuilder.create().fromJson(response, MaAuthQueryResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public MaAuthUploadResult upload(CommonUploadData data) throws WxErrorException {
    if (data == null) {
      throw new IllegalArgumentException("上传材料 data 不能为空");
    }
    try {
      String response = wxMaService.upload(OPEN_MA_AUTH_UPLOAD, new CommonUploadParam("media", data));
      return WxMaGsonBuilder.create().fromJson(response, MaAuthUploadResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public MaAuthSubmitResult resubmit(MaAuthResubmitParam param) throws WxErrorException {
    if (param == null || param.getAuthData() == null) {
      throw new IllegalArgumentException("resubmit 认证请求参数不能为空");
    }
    try {
      String response = wxMaService.post(OPEN_MA_AUTH_RESUBMIT, param);
      return WxMaGsonBuilder.create().fromJson(response, MaAuthSubmitResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public MaAuthQueryIdentityTreeResult queryIdentityTree() throws WxErrorException {
    try {
      String response = wxMaService.get(OPEN_MA_AUTH_IDENTITY, null);
      return WxMaGsonBuilder.create().fromJson(response, MaAuthQueryIdentityTreeResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
