package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpHrService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldData;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldDataResp;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldInfoResp;
import me.chanjar.weixin.cp.bean.hr.WxCpHrGetStaffInfoRequest;
import me.chanjar.weixin.cp.bean.hr.WxCpHrUpdateStaffInfoRequest;
import me.chanjar.weixin.cp.bean.hr.WxCpHrUpdateStaffInfoResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Hr.*;

/**
 * 人事助手相关接口实现类.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/99131
 *
 * @author <a href="https://github.com/leejoker">leejoker</a> created on 2024-01-01
 */
@RequiredArgsConstructor
public class WxCpHrServiceImpl implements WxCpHrService {

  private final WxCpService cpService;

  @Override
  public WxCpHrEmployeeFieldInfoResp getFieldInfo(List<String> fields) throws WxErrorException {
    String response = getAndSanitize(GET_FIELD_INFO);
    return WxCpHrEmployeeFieldInfoResp.fromJson(response);
  }

  @Override
  public WxCpHrEmployeeFieldDataResp getEmployeeFieldInfo(String userid, List<String> fields) throws WxErrorException {
    return getEmployeeFieldInfo(userid, false, fields);
  }

  @Override
  public WxCpHrEmployeeFieldDataResp getEmployeeFieldInfo(String userid, boolean getAll, List<String> fields) throws WxErrorException {
    if (StringUtils.isBlank(userid)) {
      throw new IllegalArgumentException("userid 不能为空");
    }
    if (!getAll && (fields == null || fields.isEmpty())) {
      throw new IllegalArgumentException("getAll 为 false 时 fields 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("userid", userid);
    jsonObject.addProperty("get_all", getAll);
    if (!getAll && fields != null && !fields.isEmpty()) {
      JsonArray fieldIdsArray = new JsonArray();
      for (String field : fields) {
        if (StringUtils.isBlank(field)) {
          throw new IllegalArgumentException("fieldid 不能为空");
        }
        int fieldId;
        try {
          fieldId = Integer.parseInt(field.trim());
        } catch (NumberFormatException e) {
          throw new IllegalArgumentException("fieldid 必须为整数: " + field, e);
        }
        JsonObject item = new JsonObject();
        item.addProperty("fieldid", fieldId);
        item.addProperty("sub_idx", 0);
        fieldIdsArray.add(item);
      }
      jsonObject.add("fieldids", fieldIdsArray);
    }
    String response = postAndSanitize(GET_EMPLOYEE_FIELD_INFO, jsonObject.toString());
    return WxCpHrEmployeeFieldDataResp.fromJson(response);
  }

  @Override
  public WxCpHrEmployeeFieldDataResp getEmployeeFieldInfo(WxCpHrGetStaffInfoRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getUserid())) {
      throw new IllegalArgumentException("userid 不能为空");
    }
    boolean getAll = Boolean.TRUE.equals(request.getGetAll());
    if (!getAll && (request.getFieldIds() == null || request.getFieldIds().isEmpty())) {
      throw new IllegalArgumentException("getAll 为 false 时 fieldIds 不能为空");
    }
    String response = postAndSanitize(GET_EMPLOYEE_FIELD_INFO, request.toJson());
    return WxCpHrEmployeeFieldDataResp.fromJson(response);
  }

  @Override
  public void updateEmployeeFieldInfo(String userid, List<WxCpHrEmployeeFieldData.FieldItem> fieldList) throws WxErrorException {
    if (StringUtils.isBlank(userid)) {
      throw new IllegalArgumentException("userid 不能为空");
    }
    if (fieldList == null || fieldList.isEmpty()) {
      throw new IllegalArgumentException("fieldList 不能为空");
    }
    List<WxCpHrUpdateStaffInfoRequest.FieldUpdateItem> updateItems = new ArrayList<>(fieldList.size());
    for (WxCpHrEmployeeFieldData.FieldItem item : fieldList) {
      if (item == null || item.getFieldId() == null) {
        throw new IllegalArgumentException("fieldid 不能为空");
      }
      String valueString = item.getValueString();
      if (valueString == null && item.getFieldValue() != null) {
        valueString = item.getFieldValue().getTextValue();
      }
      updateItems.add(WxCpHrUpdateStaffInfoRequest.FieldUpdateItem.builder()
        .fieldId(item.getFieldId())
        .subIdx(item.getSubIdx() == null ? 0 : item.getSubIdx())
        .valueString(valueString)
        .valueUint64(item.getValueUint64())
        .valueUint32(item.getValueUint32())
        .valueInt64(item.getValueInt64())
        .valueMobile(item.getValueMobile())
        .build());
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("userid", userid);
    jsonObject.add("update_items", WxCpGsonBuilder.create().toJsonTree(updateItems));
    postAndSanitize(UPDATE_EMPLOYEE_FIELD_INFO, jsonObject.toString());
  }

  @Override
  public WxCpHrUpdateStaffInfoResp updateEmployeeFieldInfo(WxCpHrUpdateStaffInfoRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getUserid())) {
      throw new IllegalArgumentException("userid 不能为空");
    }
    boolean emptyUpdates = request.getUpdateItems() == null || request.getUpdateItems().isEmpty();
    boolean emptyRemoves = request.getRemoveItems() == null || request.getRemoveItems().isEmpty();
    boolean emptyInserts = request.getInsertItems() == null || request.getInsertItems().isEmpty();
    if (emptyUpdates && emptyRemoves && emptyInserts) {
      throw new IllegalArgumentException("update_items、remove_items、insert_items 不能同时为空");
    }
    String response = postAndSanitize(UPDATE_EMPLOYEE_FIELD_INFO, request.toJson());
    return WxCpHrUpdateStaffInfoResp.fromJson(response);
  }

  private String getAndSanitize(String path) throws WxErrorException {
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return this.cpService.get(url, null);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postAndSanitize(String path, String body) throws WxErrorException {
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return this.cpService.post(url, body);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
