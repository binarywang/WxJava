package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpSecurityTrustDeviceService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceBatchResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceImportRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceImportResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceListResult;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.SecurityTrustDevice.APPROVE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.SecurityTrustDevice.DELETE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.SecurityTrustDevice.GET_BY_USER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.SecurityTrustDevice.IMPORT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.SecurityTrustDevice.LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.SecurityTrustDevice.REJECT;

/** 企业微信安全管理可信设备接口实现。 */
@RequiredArgsConstructor
public class WxCpSecurityTrustDeviceServiceImpl implements WxCpSecurityTrustDeviceService {
  private static final int MAX_DEVICE_BATCH_SIZE = 100;

  private final WxCpService cpService;

  protected <T extends WxCpBaseResp> T post(String path, JsonObject request, Class<T> type) throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = cpService.post(url, request.toString());
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpSecurityTrustDeviceImportResult importDevices(WxCpSecurityTrustDeviceImportRequest request)
    throws WxErrorException {
    if (request == null || request.getDeviceList() == null || request.getDeviceList().isEmpty()
      || request.getDeviceList().size() > MAX_DEVICE_BATCH_SIZE) {
      throw new IllegalArgumentException("device_list不能为空且单次最多导入100条");
    }
    for (WxCpSecurityTrustDeviceImportRequest.DeviceItem item : request.getDeviceList()) {
      if (item == null) {
        throw new IllegalArgumentException("设备项不能为空");
      }
      String system = item.getSystem();
      if ("Windows".equals(system)) {
        List<String> macAddr = item.getMacAddr();
        if (macAddr == null || macAddr.isEmpty() || macAddr.size() > MAX_DEVICE_BATCH_SIZE) {
          throw new IllegalArgumentException("Windows设备的mac_addr必填且最多100个");
        }
        if (item.getHarddiskUuid() != null && item.getHarddiskUuid().size() > MAX_DEVICE_BATCH_SIZE) {
          throw new IllegalArgumentException("Windows设备的harddisk_uuid最多100个");
        }
      } else if ("Mac".equals(system)) {
        if (StringUtils.isBlank(item.getSeqNo())) {
          throw new IllegalArgumentException("Mac设备的seq_no不能为空");
        }
        if (item.getMacAddr() != null && item.getMacAddr().size() > MAX_DEVICE_BATCH_SIZE) {
          throw new IllegalArgumentException("Mac设备的mac_addr最多100个");
        }
      } else {
        throw new IllegalArgumentException("设备system须为Windows或Mac");
      }
    }
    return post(IMPORT, WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject(),
      WxCpSecurityTrustDeviceImportResult.class);
  }

  protected void validateDeviceType(int type) {
    if (type < 1 || type > 3) {
      throw new IllegalArgumentException("查询设备type须为1(可信企业设备)、2(未知设备)或3(可信个人设备)");
    }
  }

  @Override
  public WxCpSecurityTrustDeviceListResult listDevices(int type, String cursor, Integer limit)
    throws WxErrorException {
    validateDeviceType(type);
    if (limit != null && (limit < 1 || limit > MAX_DEVICE_BATCH_SIZE)) {
      throw new IllegalArgumentException("limit须在1至100之间");
    }
    JsonObject body = new JsonObject();
    body.addProperty("type", type);
    if (cursor != null) {
      body.addProperty("cursor", cursor);
    }
    if (limit != null) {
      body.addProperty("limit", limit);
    }
    return post(LIST, body, WxCpSecurityTrustDeviceListResult.class);
  }

  @Override
  public WxCpSecurityTrustDeviceListResult getDevicesByUser(String lastLoginUserId, int type)
    throws WxErrorException {
    if (StringUtils.isBlank(lastLoginUserId)) {
      throw new IllegalArgumentException("last_login_userid不能为空");
    }
    validateDeviceType(type);
    JsonObject body = new JsonObject();
    body.addProperty("last_login_userid", lastLoginUserId);
    body.addProperty("type", type);
    return post(GET_BY_USER, body, WxCpSecurityTrustDeviceListResult.class);
  }

  protected void validateDeviceCodes(List<String> deviceCodeList) {
    if (deviceCodeList == null || deviceCodeList.isEmpty() || deviceCodeList.size() > MAX_DEVICE_BATCH_SIZE) {
      throw new IllegalArgumentException("device_code_list不能为空且单次最多100个");
    }
    for (String code : deviceCodeList) {
      if (StringUtils.isBlank(code)) {
        throw new IllegalArgumentException("device_code_list不能包含空设备编码");
      }
    }
  }

  @Override
  public void deleteDevices(int type, List<String> deviceCodeList) throws WxErrorException {
    validateDeviceType(type);
    validateDeviceCodes(deviceCodeList);
    JsonObject body = new JsonObject();
    body.addProperty("type", type);
    body.add("device_code_list", WxCpGsonBuilder.create().toJsonTree(deviceCodeList));
    post(DELETE, body, WxCpBaseResp.class);
  }

  @Override
  public WxCpSecurityTrustDeviceBatchResult approveDevices(List<String> deviceCodeList) throws WxErrorException {
    validateDeviceCodes(deviceCodeList);
    JsonObject body = new JsonObject();
    body.add("device_code_list", WxCpGsonBuilder.create().toJsonTree(deviceCodeList));
    return post(APPROVE, body, WxCpSecurityTrustDeviceBatchResult.class);
  }

  @Override
  public WxCpSecurityTrustDeviceBatchResult rejectDevices(List<String> deviceCodeList) throws WxErrorException {
    validateDeviceCodes(deviceCodeList);
    JsonObject body = new JsonObject();
    body.add("device_code_list", WxCpGsonBuilder.create().toJsonTree(deviceCodeList));
    return post(REJECT, body, WxCpSecurityTrustDeviceBatchResult.class);
  }
}
