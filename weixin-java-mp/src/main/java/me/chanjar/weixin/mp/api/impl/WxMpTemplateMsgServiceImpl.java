package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpTemplateMsgService;
import me.chanjar.weixin.mp.bean.template.WxMpBlockedTemplateResult;
import me.chanjar.weixin.mp.bean.template.WxMpTemplate;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateIndustry;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.TemplateMsg.*;

/**
 * <pre>
 * Created by Binary Wang on 2016-10-14.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxMpTemplateMsgServiceImpl implements WxMpTemplateMsgService {
  private final WxMpService wxMpService;

  @Override
  public String sendTemplateMsg(WxMpTemplateMessage templateMessage) throws WxErrorException {
    if (templateMessage == null || StringUtils.isAnyBlank(templateMessage.getToUser(), templateMessage.getTemplateId())) {
      throw new IllegalArgumentException("模板消息接收者 touser 与 templateId 不能为空");
    }
    try {
      String responseContent = this.wxMpService.post(MESSAGE_TEMPLATE_SEND, templateMessage.toJson());
      final JsonObject jsonObject = GsonParser.parse(responseContent);
      if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() == 0) {
        return jsonObject.get("msgid").getAsString();
      }
      throw new WxErrorException(WxError.fromJson(responseContent, WxType.MP));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean setIndustry(WxMpTemplateIndustry wxMpIndustry) throws WxErrorException {
    if (null == wxMpIndustry.getPrimaryIndustry() || null == wxMpIndustry.getPrimaryIndustry().getCode()
      || null == wxMpIndustry.getSecondIndustry() || null == wxMpIndustry.getSecondIndustry().getCode()) {
      throw new IllegalArgumentException("行业Id不能为空，请核实");
    }

    this.wxMpService.post(TEMPLATE_API_SET_INDUSTRY, wxMpIndustry.toJson());
    return true;
  }

  @Override
  public WxMpTemplateIndustry getIndustry() throws WxErrorException {
    String responseContent = this.wxMpService.get(TEMPLATE_GET_INDUSTRY, null);
    return WxMpTemplateIndustry.fromJson(responseContent);
  }

  @Override
  public String addTemplate(String shortTemplateId) throws WxErrorException {
    return this.addTemplate(shortTemplateId, Collections.emptyList());
  }

  @Override
  public String addTemplate(String shortTemplateId, List<String> keywordNameList) throws WxErrorException {
    if (StringUtils.isBlank(shortTemplateId)) {
      throw new IllegalArgumentException("template_id_short 不能为空");
    }
    JsonObject jsonObject = new JsonObject();

    JsonArray jsonArray = new JsonArray();
    if (keywordNameList != null) {
      keywordNameList.forEach(jsonArray::add);
    }

    jsonObject.addProperty("template_id_short", shortTemplateId);
    jsonObject.add("keyword_name_list", jsonArray);

    String responseContent = this.wxMpService.post(TEMPLATE_API_ADD_TEMPLATE, jsonObject.toString());
    final JsonObject result = GsonParser.parse(responseContent);
    if (result.get(WxConsts.ERR_CODE).getAsInt() == 0) {
      return result.get("template_id").getAsString();
    }

    throw new WxErrorException(WxError.fromJson(responseContent, WxType.MP));
  }

  @Override
  public List<WxMpTemplate> getAllPrivateTemplate() throws WxErrorException {
    return WxMpTemplate.fromJson(this.wxMpService.get(TEMPLATE_GET_ALL_PRIVATE_TEMPLATE, null));
  }

  @Override
  public boolean delPrivateTemplate(String templateId) throws WxErrorException {
    if (StringUtils.isBlank(templateId)) {
      throw new IllegalArgumentException("template_id 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("template_id", templateId);
    String responseContent = this.wxMpService.post(TEMPLATE_DEL_PRIVATE_TEMPLATE, jsonObject.toString());
    WxError error = WxError.fromJson(responseContent, WxType.MP);
    if (error.getErrorCode() == 0) {
      return true;
    }

    throw new WxErrorException(error);
  }

  @Override
  public WxMpBlockedTemplateResult queryBlockedTemplateMessages(String templateMessageId, long largestId, int limit)
      throws WxErrorException {
    if (StringUtils.isBlank(templateMessageId)) {
      throw new IllegalArgumentException("tmpl_msg_id 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("tmpl_msg_id", templateMessageId);
    body.addProperty("largest_id", largestId);
    body.addProperty("limit", limit);
    try {
      String response = wxMpService.post(QUERY_BLOCKED_TEMPLATE_MESSAGES, body.toString());
      return WxMpGsonBuilder.create().fromJson(response, WxMpBlockedTemplateResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
