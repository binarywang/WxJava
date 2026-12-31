package cn.binarywang.wx.miniapp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfGetBusinessResponse;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfListBusinessResponse;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfRegisterBusinessResponse;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfGetBusinessRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfRegisterBusinessRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfTypingRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfUpdateBusinessRequest;
import cn.binarywang.wx.miniapp.api.WxMaKefuService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfInfo;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfList;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfOnlineList;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfSession;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfSessionList;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfAccountRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfSessionRequest;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Kefu.*;

/**
 * 小程序客服管理服务实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxMaKefuServiceImpl implements WxMaKefuService {

  // 小程序客服管理接口URL
  private static final String KFLIST_GET_URL = "https://api.weixin.qq.com/cgi-bin/customservice/getkflist";
  private static final String KFACCOUNT_ADD_URL = "https://api.weixin.qq.com/customservice/kfaccount/add";
  private static final String KFACCOUNT_UPDATE_URL = "https://api.weixin.qq.com/customservice/kfaccount/update";
  private static final String KFACCOUNT_DEL_URL = "https://api.weixin.qq.com/customservice/kfaccount/del?kf_account=%s";
  private static final String KFACCOUNT_DEL_POST_URL = "https://api.weixin.qq.com/customservice/kfaccount/del";
  private static final String KFSESSION_CREATE_URL = "https://api.weixin.qq.com/customservice/kfsession/create";
  private static final String KFSESSION_CLOSE_URL = "https://api.weixin.qq.com/customservice/kfsession/close";
  private static final String KFSESSION_GET_URL = "https://api.weixin.qq.com/customservice/kfsession/getsession?openid=%s";
  private static final String KFSESSION_LIST_URL = "https://api.weixin.qq.com/customservice/kfsession/getsessionlist?kf_account=%s";

  private final WxMaService service;

  @Override
  public WxMaKfList kfList() throws WxErrorException {
    return kfList(null);
  }

  @Override
  public WxMaKfList kfList(String businessId) throws WxErrorException {
    String query = StringUtils.isBlank(businessId)
        ? null
        : "business_id=" + SensitiveRequestUtils.encodeQueryValue(businessId);
    try {
      String responseContent = this.service.get(KFLIST_GET_URL, query);
      checkErrcodeIfPresent(responseContent);
      return WxMaKfList.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean kfAccountAdd(WxMaKfAccountRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    WxMaKfAccountRequest copy = WxMaGsonBuilder.create().fromJson(request.toJson(), WxMaKfAccountRequest.class);
    if (StringUtils.isBlank(copy.getNickname()) && StringUtils.isNotBlank(copy.getKfNick())) {
      copy.setNickname(copy.getKfNick());
    }
    try {
      String responseContent = this.service.post(KFACCOUNT_ADD_URL, copy.toJson());
      checkErrcodeIfPresent(responseContent);
      return responseContent != null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean kfAccountUpdate(WxMaKfAccountRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    WxMaKfAccountRequest copy = WxMaGsonBuilder.create().fromJson(request.toJson(), WxMaKfAccountRequest.class);
    if (StringUtils.isBlank(copy.getNickname()) && StringUtils.isNotBlank(copy.getKfNick())) {
      copy.setNickname(copy.getKfNick());
    }
    try {
      String responseContent = this.service.post(KFACCOUNT_UPDATE_URL, copy.toJson());
      checkErrcodeIfPresent(responseContent);
      return responseContent != null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean kfAccountDel(String kfAccount) throws WxErrorException {
    if (StringUtils.isBlank(kfAccount)) {
      throw new WxErrorException("kfAccount cannot be blank");
    }
    String url = String.format(KFACCOUNT_DEL_URL, SensitiveRequestUtils.encodeQueryValue(kfAccount));
    try {
      String responseContent = this.service.get(url, null);
      checkErrcodeIfPresent(responseContent);
      return responseContent != null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean kfAccountDel(String kfAccount, String businessId) throws WxErrorException {
    if (StringUtils.isBlank(kfAccount)) {
      throw new WxErrorException("kfAccount cannot be blank");
    }
    JsonObject body = new JsonObject();
    body.addProperty("kf_account", kfAccount);
    if (StringUtils.isNotBlank(businessId)) {
      body.addProperty("business_id", businessId);
    }
    try {
      String responseContent = this.service.post(KFACCOUNT_DEL_POST_URL, body.toString());
      checkErrcodeIfPresent(responseContent);
      return responseContent != null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean kfSessionCreate(String openid, String kfAccount) throws WxErrorException {
    if (StringUtils.isAnyBlank(openid, kfAccount)) {
      throw new WxErrorException("openid and kfAccount cannot be blank");
    }
    WxMaKfSessionRequest request = WxMaKfSessionRequest.builder()
        .kfAccount(kfAccount)
        .openid(openid)
        .build();
    try {
      String responseContent = this.service.post(KFSESSION_CREATE_URL, request.toJson());
      checkErrcodeIfPresent(responseContent);
      return responseContent != null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean kfSessionClose(String openid, String kfAccount) throws WxErrorException {
    if (StringUtils.isAnyBlank(openid, kfAccount)) {
      throw new WxErrorException("openid and kfAccount cannot be blank");
    }
    WxMaKfSessionRequest request = WxMaKfSessionRequest.builder()
        .kfAccount(kfAccount)
        .openid(openid)
        .build();
    try {
      String responseContent = this.service.post(KFSESSION_CLOSE_URL, request.toJson());
      checkErrcodeIfPresent(responseContent);
      return responseContent != null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaKfSession kfSessionGet(String openid) throws WxErrorException {
    if (StringUtils.isBlank(openid)) {
      throw new WxErrorException("openid cannot be blank");
    }
    String url = String.format(KFSESSION_GET_URL, SensitiveRequestUtils.encodeQueryValue(openid));
    try {
      String responseContent = this.service.get(url, null);
      checkErrcodeIfPresent(responseContent);
      return WxMaKfSession.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaKfSessionList kfSessionList(String kfAccount) throws WxErrorException {
    if (StringUtils.isBlank(kfAccount)) {
      throw new WxErrorException("kfAccount cannot be blank");
    }
    String url = String.format(KFSESSION_LIST_URL, SensitiveRequestUtils.encodeQueryValue(kfAccount));
    try {
      String responseContent = this.service.get(url, null);
      checkErrcodeIfPresent(responseContent);
      return WxMaKfSessionList.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaBaseResponse setTyping(WxMaKfTypingRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(this.service, SET_TYPING_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse setKfAdmin(String kfOpenid, String businessId) throws WxErrorException {
    return WxMaSensitiveRequest.get(this.service, SET_KF_ADMIN_URL, adminQuery(kfOpenid, businessId), WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse cancelKfAdmin(String kfOpenid, String businessId) throws WxErrorException {
    return WxMaSensitiveRequest.get(this.service, CANCEL_KF_ADMIN_URL, adminQuery(kfOpenid, businessId), WxMaBaseResponse.class);
  }

  @Override
  public WxMaKfRegisterBusinessResponse registerBusiness(WxMaKfRegisterBusinessRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(this.service, REGISTER_BUSINESS_URL, request, WxMaKfRegisterBusinessResponse.class);
  }

  @Override
  public WxMaBaseResponse updateBusiness(WxMaKfUpdateBusinessRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(this.service, UPDATE_BUSINESS_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaKfGetBusinessResponse getBusiness(WxMaKfGetBusinessRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(this.service, GET_BUSINESS_URL, request, WxMaKfGetBusinessResponse.class);
  }

  @Override
  public WxMaKfListBusinessResponse listBusiness(int offset, int count) throws WxErrorException {
    return WxMaSensitiveRequest.post(this.service, LIST_BUSINESS_URL, businessPage(offset, count), WxMaKfListBusinessResponse.class);
  }

  @Override
  public WxMaKfOnlineList kfOnlineList(String businessId) throws WxErrorException {
    String query = businessId == null || businessId.isEmpty()
        ? null
        : "business_id=" + SensitiveRequestUtils.encodeQueryValue(businessId);
    return WxMaSensitiveRequest.get(this.service, GET_ONLINE_KF_LIST_URL, query, WxMaKfOnlineList.class);
  }

  private String adminQuery(String openid, String businessId) {
    String query = "kf_openid=" + SensitiveRequestUtils.encodeQueryValue(openid);
    if (businessId != null) {
      return query + "&business_id=" + SensitiveRequestUtils.encodeQueryValue(businessId);
    }
    return query;
  }

  private JsonObject businessPage(int offset, int count) {
    JsonObject body = new JsonObject();
    body.addProperty("offset", offset);
    body.addProperty("count", count);
    return body;
  }

  private void checkErrcodeIfPresent(String responseContent) throws WxErrorException {
    if (StringUtils.isBlank(responseContent)) {
      return;
    }
    WxError error = WxError.fromJson(responseContent, WxType.MiniApp);
    if (error.getErrorCode() != 0) {
      throw new WxErrorException(error);
    }
  }
}
