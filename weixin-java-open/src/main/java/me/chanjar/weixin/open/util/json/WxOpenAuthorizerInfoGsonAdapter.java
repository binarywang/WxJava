package me.chanjar.weixin.open.util.json;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizerInfo;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * @author <a href="https://github.com/007gzs">007</a>
 */
public class WxOpenAuthorizerInfoGsonAdapter implements JsonDeserializer<WxOpenAuthorizerInfo> {

  private static final String VERIFY_TYPE_INFO = "verify_type_info";
  private static final String SERVICE_TYPE_INFO = "service_type_info";
  private static final String MINI_PROGRAM_INFO = "MiniProgramInfo";
  private static final String BASIC_CONFIG = "basic_config";
  private static final String CHANNELS_INFO = "channels_info";
  private static final String STORE_INFO = "store_info";
  private static final String TALENT_INFO = "talent_info";
  private static final String SUPPLIER_INFO = "supplier_info";

  @Override
  public WxOpenAuthorizerInfo deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
    WxOpenAuthorizerInfo authorizationInfo = new WxOpenAuthorizerInfo();
    JsonObject jsonObject = jsonElement.getAsJsonObject();

    authorizationInfo.setNickName(GsonHelper.getString(jsonObject, "nick_name"));
    authorizationInfo.setHeadImg(GsonHelper.getString(jsonObject, "head_img"));
    authorizationInfo.setUserName(GsonHelper.getString(jsonObject, "user_name"));
    authorizationInfo.setPrincipalName(GsonHelper.getString(jsonObject, "principal_name"));
    authorizationInfo.setAlias(GsonHelper.getString(jsonObject, "alias"));
    authorizationInfo.setQrcodeUrl(GsonHelper.getString(jsonObject, "qrcode_url"));
    authorizationInfo.setAccountStatus(GsonHelper.getInteger(jsonObject, "account_status"));
    authorizationInfo.setSignature(GsonHelper.getString(jsonObject, "signature"));
    authorizationInfo.setRegisterType(GsonHelper.getInteger(jsonObject, "register_type"));

    if (jsonObject.has(SERVICE_TYPE_INFO) && jsonObject.get(SERVICE_TYPE_INFO).isJsonObject()) {
      authorizationInfo.setServiceTypeInfo(GsonHelper.getInteger(jsonObject.getAsJsonObject(SERVICE_TYPE_INFO), "id"));
    }
    if (jsonObject.has(VERIFY_TYPE_INFO) && jsonObject.get(VERIFY_TYPE_INFO).isJsonObject()) {
      authorizationInfo.setVerifyTypeInfo(GsonHelper.getInteger(jsonObject.getAsJsonObject(VERIFY_TYPE_INFO), "id"));
    }
    if (jsonObject.has(BASIC_CONFIG) && !jsonObject.get(BASIC_CONFIG).isJsonNull()) {
      authorizationInfo.setBasicConfig(WxOpenGsonBuilder.create().fromJson(jsonObject.get(BASIC_CONFIG),
        new TypeToken<WxOpenAuthorizerInfo.BasicConfig>() {
        }.getType()));
    }
    if (jsonObject.has(CHANNELS_INFO) && !jsonObject.get(CHANNELS_INFO).isJsonNull()) {
      authorizationInfo.setChannelsInfo(WxOpenGsonBuilder.create().fromJson(jsonObject.get(CHANNELS_INFO),
        WxOpenAuthorizerInfo.TypeInfo.class));
    }
    if (jsonObject.has(STORE_INFO) && !jsonObject.get(STORE_INFO).isJsonNull()) {
      authorizationInfo.setStoreInfo(WxOpenGsonBuilder.create().fromJson(jsonObject.get(STORE_INFO),
        WxOpenAuthorizerInfo.TypeInfo.class));
    }
    if (jsonObject.has(TALENT_INFO) && !jsonObject.get(TALENT_INFO).isJsonNull()) {
      authorizationInfo.setTalentInfo(WxOpenGsonBuilder.create().fromJson(jsonObject.get(TALENT_INFO),
        WxOpenAuthorizerInfo.TypeInfo.class));
    }
    if (jsonObject.has(SUPPLIER_INFO) && !jsonObject.get(SUPPLIER_INFO).isJsonNull()) {
      authorizationInfo.setSupplierInfo(WxOpenGsonBuilder.create().fromJson(jsonObject.get(SUPPLIER_INFO),
        WxOpenAuthorizerInfo.TypeInfo.class));
    }
    Map<String, Integer> businessInfo = WxOpenGsonBuilder.create().fromJson(jsonObject.get("business_info"),
      new TypeToken<Map<String, Integer>>() {
      }.getType());
    authorizationInfo.setBusinessInfo(businessInfo);
    if (jsonObject.has(MINI_PROGRAM_INFO) && !jsonObject.get(MINI_PROGRAM_INFO).isJsonNull()) {
      WxOpenAuthorizerInfo.MiniProgramInfo miniProgramInfo = WxOpenGsonBuilder.create().fromJson(jsonObject.get(MINI_PROGRAM_INFO),
        new TypeToken<WxOpenAuthorizerInfo.MiniProgramInfo>() {
        }.getType());
      authorizationInfo.setMiniProgramInfo(miniProgramInfo);
    }
    return authorizationInfo;
  }
}
