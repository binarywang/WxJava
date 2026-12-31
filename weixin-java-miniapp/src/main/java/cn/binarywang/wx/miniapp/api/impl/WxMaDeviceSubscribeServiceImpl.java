package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaDeviceSubscribeService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.device.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.util.List;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.DeviceSubscribe.ADD_IOT_GROUP_DEVICE_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.DeviceSubscribe.CREATE_IOT_GROUP_ID_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.DeviceSubscribe.GET_IOT_GROUP_INFO_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.DeviceSubscribe.GET_SN_TICKET_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.DeviceSubscribe.REMOVE_IOT_GROUP_DEVICE_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.DeviceSubscribe.SEND_DEVICE_SUBSCRIBE_MSG_URL;

/**
 * 小程序设备订阅消息相关 API.
 *
 * @author <a href="https://github.com/leejuncheng">JCLee</a>
 * @since 2021-12-16 17:13:35
 */
@RequiredArgsConstructor
public class WxMaDeviceSubscribeServiceImpl implements WxMaDeviceSubscribeService {

  private final WxMaService service;

  @Override
  public String getSnTicket(WxMaDeviceTicketRequest deviceTicketRequest) throws WxErrorException {
    if (deviceTicketRequest == null) {
      throw new WxErrorException("获取设备票据请求参数不能为空");
    }
    JsonObject jsonObject = postAndCheck(GET_SN_TICKET_URL, deviceTicketRequest.toJson());
    return jsonObject.get("sn_ticket").getAsString();
  }

  @Override
  public void sendDeviceSubscribeMsg(WxMaDeviceSubscribeMessageRequest deviceSubscribeMessageRequest) throws WxErrorException {
    if (deviceSubscribeMessageRequest == null) {
      throw new WxErrorException("发送设备订阅消息请求参数不能为空");
    }
    postAndCheck(SEND_DEVICE_SUBSCRIBE_MSG_URL, deviceSubscribeMessageRequest.toJson());
  }

  @Override
  public String createIotGroupId(WxMaCreateIotGroupIdRequest createIotGroupIdRequest) throws WxErrorException {
    if (createIotGroupIdRequest == null) {
      throw new WxErrorException("创建设备组请求参数不能为空");
    }
    JsonObject jsonObject = postAndCheck(CREATE_IOT_GROUP_ID_URL, createIotGroupIdRequest.toJson());
    return jsonObject.get("group_id").getAsString();
  }

  @Override
  public WxMaIotGroupDeviceInfoResponse getIotGroupInfo(WxMaGetIotGroupInfoRequest getIotGroupInfoRequest) throws WxErrorException {
    if (getIotGroupInfoRequest == null) {
      throw new WxErrorException("查询设备组信息请求参数不能为空");
    }
    String responseContent = postRawAndCheck(GET_IOT_GROUP_INFO_URL, getIotGroupInfoRequest.toJson());
    return WxGsonBuilder.create().fromJson(responseContent, WxMaIotGroupDeviceInfoResponse.class);
  }

  @Override
  public List<WxMaDeviceTicketRequest> addIotGroupDevice(WxMaIotGroupDeviceRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("设备组添加设备请求参数不能为空");
    }
    JsonObject jsonObject = postAndCheck(ADD_IOT_GROUP_DEVICE_URL, request.toJson());
    return WxMaGsonBuilder.create().fromJson(jsonObject.getAsJsonArray("device_list"),
      new TypeToken<List<WxMaDeviceTicketRequest>>() {
      }.getType());
  }

  @Override
  public List<WxMaDeviceTicketRequest> removeIotGroupDevice(WxMaIotGroupDeviceRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("设备组删除设备请求参数不能为空");
    }
    JsonObject jsonObject = postAndCheck(REMOVE_IOT_GROUP_DEVICE_URL, request.toJson());
    return WxMaGsonBuilder.create().fromJson(jsonObject.getAsJsonArray("device_list"),
      new TypeToken<List<WxMaDeviceTicketRequest>>() {
      }.getType());
  }

  private JsonObject postAndCheck(String url, String payload) throws WxErrorException {
    return GsonParser.parse(postRawAndCheck(url, payload));
  }

  private String postRawAndCheck(String url, String payload) throws WxErrorException {
    try {
      String responseContent = this.service.post(url, payload);
      JsonObject jsonObject = GsonParser.parse(responseContent);
      if (jsonObject.has(WxConsts.ERR_CODE) && !jsonObject.get(WxConsts.ERR_CODE).isJsonNull()
        && jsonObject.get(WxConsts.ERR_CODE).getAsInt() != 0) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return responseContent;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
