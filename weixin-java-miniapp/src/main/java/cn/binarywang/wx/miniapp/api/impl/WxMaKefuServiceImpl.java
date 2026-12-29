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
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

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
  private static final String KFSESSION_CREATE_URL = "https://api.weixin.qq.com/customservice/kfsession/create";
  private static final String KFSESSION_CLOSE_URL = "https://api.weixin.qq.com/customservice/kfsession/close";
  private static final String KFSESSION_GET_URL = "https://api.weixin.qq.com/customservice/kfsession/getsession?openid=%s";
  private static final String KFSESSION_LIST_URL = "https://api.weixin.qq.com/customservice/kfsession/getsessionlist?kf_account=%s";

  private final WxMaService service;

  @Override
  public WxMaKfList kfList() throws WxErrorException {
    String responseContent = this.service.get(KFLIST_GET_URL, null);
    return WxMaKfList.fromJson(responseContent);
  }

  @Override
  public boolean kfAccountAdd(WxMaKfAccountRequest request) throws WxErrorException {
    String responseContent = this.service.post(KFACCOUNT_ADD_URL, request.toJson());
    return responseContent != null;
  }

  @Override
  public boolean kfAccountUpdate(WxMaKfAccountRequest request) throws WxErrorException {
    String responseContent = this.service.post(KFACCOUNT_UPDATE_URL, request.toJson());
    return responseContent != null;
  }

  @Override
  public boolean kfAccountDel(String kfAccount) throws WxErrorException {
    String url = String.format(KFACCOUNT_DEL_URL, kfAccount);
    String responseContent = this.service.get(url, null);
    return responseContent != null;
  }

  @Override
  public boolean kfSessionCreate(String openid, String kfAccount) throws WxErrorException {
    WxMaKfSessionRequest request = WxMaKfSessionRequest.builder()
        .kfAccount(kfAccount)
        .openid(openid)
        .build();
    String responseContent = this.service.post(KFSESSION_CREATE_URL, request.toJson());
    return responseContent != null;
  }

  @Override
  public boolean kfSessionClose(String openid, String kfAccount) throws WxErrorException {
    WxMaKfSessionRequest request = WxMaKfSessionRequest.builder()
        .kfAccount(kfAccount)
        .openid(openid)
        .build();
    String responseContent = this.service.post(KFSESSION_CLOSE_URL, request.toJson());
    return responseContent != null;
  }

  @Override
  public WxMaKfSession kfSessionGet(String openid) throws WxErrorException {
    String url = String.format(KFSESSION_GET_URL, openid);
    String responseContent = this.service.get(url, null);
    return WxMaKfSession.fromJson(responseContent);
  }

  @Override
  public WxMaKfSessionList kfSessionList(String kfAccount) throws WxErrorException {
    String url = String.format(KFSESSION_LIST_URL, kfAccount);
    String responseContent = this.service.get(url, null);
    return WxMaKfSessionList.fromJson(responseContent);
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
}
