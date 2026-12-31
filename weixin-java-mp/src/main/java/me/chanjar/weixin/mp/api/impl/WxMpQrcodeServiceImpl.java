package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpQrcodeService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpAddRequest;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpDeleteRequest;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpGetRequest;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpGetResult;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;
import me.chanjar.weixin.mp.util.requestexecuter.qrcode.QrCodeRequestExecutor;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Qrcode.*;

/**
 * Created by Binary Wang on 2016/7/21.
 *
 * @author Binary Wang
 */
@RequiredArgsConstructor
public class WxMpQrcodeServiceImpl implements WxMpQrcodeService {
  private final WxMpService wxMpService;

  @Override
  public WxMpQrCodeTicket qrCodeCreateTmpTicket(int sceneId, Integer expireSeconds) throws WxErrorException {
    if (sceneId == 0) {
      throw new WxErrorException("临时二维码场景值不能为0！");
    }

    return this.createQrCode("QR_SCENE", null, sceneId, expireSeconds);
  }

  @Override
  public WxMpQrCodeTicket qrCodeCreateTmpTicket(String sceneStr, Integer expireSeconds) throws WxErrorException {
    if (StringUtils.isBlank(sceneStr)) {
      throw new WxErrorException("临时二维码场景值不能为空！");
    }

    return this.createQrCode("QR_STR_SCENE", sceneStr, null, expireSeconds);
  }

  private WxMpQrCodeTicket createQrCode(String actionName, String sceneStr, Integer sceneId, Integer expireSeconds)
    throws WxErrorException {
    //expireSeconds 该二维码有效时间，以秒为单位。 最大不超过2592000（即30天），此字段如果不填，则默认有效期为30秒。
    if (expireSeconds != null && expireSeconds > 2592000) {
      throw new WxErrorException("临时二维码有效时间最大不能超过2592000（即30天）！");
    }

    if (expireSeconds == null) {
      expireSeconds = 30;
    }

    return this.getQrCodeTicket(actionName, sceneStr, sceneId, expireSeconds);
  }

  private WxMpQrCodeTicket getQrCodeTicket(String actionName, String sceneStr, Integer sceneId, Integer expireSeconds)
    throws WxErrorException {
    JsonObject json = new JsonObject();
    json.addProperty("action_name", actionName);
    if (expireSeconds != null) {
      json.addProperty("expire_seconds", expireSeconds);
    }

    JsonObject actionInfo = new JsonObject();
    JsonObject scene = new JsonObject();
    if (sceneStr != null) {
      scene.addProperty("scene_str", sceneStr);
    } else if (sceneId != null) {
      scene.addProperty("scene_id", sceneId);
    }

    actionInfo.add("scene", scene);
    json.add("action_info", actionInfo);
    String responseContent = this.wxMpService.post(QRCODE_CREATE, json.toString());
    return WxMpQrCodeTicket.fromJson(responseContent);
  }

  @Override
  public WxMpQrCodeTicket qrCodeCreateLastTicket(int sceneId) throws WxErrorException {
    if (sceneId < 1 || sceneId > 100000) {
      throw new WxErrorException("永久二维码的场景值目前只支持1--100000！");
    }

    return this.getQrCodeTicket("QR_LIMIT_SCENE", null, sceneId, null);
  }

  @Override
  public WxMpQrCodeTicket qrCodeCreateLastTicket(String sceneStr) throws WxErrorException {
    if (StringUtils.isBlank(sceneStr)) {
      throw new IllegalArgumentException("永久二维码场景值 sceneStr 不能为空");
    }
    return this.getQrCodeTicket("QR_LIMIT_STR_SCENE", sceneStr, null, null);
  }

  @Override
  public File qrCodePicture(WxMpQrCodeTicket ticket) throws WxErrorException {
    if (ticket == null || StringUtils.isBlank(ticket.getTicket())) {
      throw new IllegalArgumentException("二维码 ticket 不能为空");
    }
    return this.wxMpService.execute(QrCodeRequestExecutor.create(this.wxMpService.getRequestHttp()), SHOW_QRCODE, ticket);
  }

  @Override
  public String qrCodePictureUrl(String ticket, boolean needShortUrl) throws WxErrorException {
    if (StringUtils.isBlank(ticket)) {
      throw new IllegalArgumentException("二维码 ticket 不能为空");
    }
    try {
      String resultUrl = String.format(SHOW_QRCODE_WITH_TICKET.getUrl(this.wxMpService.getWxMpConfigStorage()),
        URLEncoder.encode(ticket, StandardCharsets.UTF_8.name()));
      if (needShortUrl) {
        return this.wxMpService.shortUrl(resultUrl);
      }

      return resultUrl;
    } catch (UnsupportedEncodingException e) {
      throw new WxErrorException(e.getMessage());
    }
  }

  @Override
  public String qrCodePictureUrl(String ticket) throws WxErrorException {
    return this.qrCodePictureUrl(ticket, false);
  }

  @Override
  public WxMpQrcodeJumpGetResult getQrcodeJump(WxMpQrcodeJumpGetRequest request) throws WxErrorException {
    if (request == null) {
      return WxMpQrcodeJumpGetResult.fromJson(this.wxMpService.post(QRCODE_JUMP_GET, "{}"));
    }
    Integer getType = request.getGetType();
    if (getType != null) {
      if (getType == 1) {
        if (request.getPrefixList() == null || request.getPrefixList().isEmpty()
          || request.getPrefixList().size() > 200) {
          throw new IllegalArgumentException("get_type=1 时 prefix_list 不能为空且最多 200 个");
        }
      } else if (getType == 2) {
        if (request.getPageNum() == null || request.getPageNum() < 1
          || request.getPageSize() == null || request.getPageSize() < 1 || request.getPageSize() > 200) {
          throw new IllegalArgumentException("get_type=2 时 page_num(>=1) 和 page_size(1~200) 必填");
        }
      } else if (getType != 0) {
        throw new IllegalArgumentException("get_type 仅支持 0、1 或 2");
      }
    }
    String response = this.wxMpService.post(QRCODE_JUMP_GET, WxMpGsonBuilder.create().toJson(request));
    return WxMpQrcodeJumpGetResult.fromJson(response);
  }

  @Override
  public void addQrcodeJump(WxMpQrcodeJumpAddRequest request) throws WxErrorException {
    if (request == null
      || StringUtils.isBlank(request.getPrefix())
      || StringUtils.isBlank(request.getPath())
      || request.getIsEdit() == null
      || (request.getIsEdit() != 0 && request.getIsEdit() != 1)) {
      throw new IllegalArgumentException("prefix、path 和有效的 is_edit(0/1) 不能为空");
    }
    if (request.getDebugUrl() != null && request.getDebugUrl().size() > 5) {
      throw new IllegalArgumentException("debug_url 至多填写 5 个测试链接");
    }
    if (StringUtils.isBlank(request.getAppid())
      && (request.getOpenVersion() == null || request.getPermitSubRule() == null)) {
      throw new IllegalArgumentException("未传 appid（普通二维码规则）时 open_version 和 permit_sub_rule 不能为空");
    }
    this.wxMpService.post(QRCODE_JUMP_ADD, WxMpGsonBuilder.create().toJson(request));
  }

  @Override
  public void publishQrcodeJump(String prefix) throws WxErrorException {
    if (StringUtils.isBlank(prefix)) {
      throw new IllegalArgumentException("prefix 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("prefix", prefix);
    this.wxMpService.post(QRCODE_JUMP_PUBLISH, body.toString());
  }

  @Override
  public void deleteQrcodeJump(WxMpQrcodeJumpDeleteRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getPrefix())) {
      throw new IllegalArgumentException("prefix 不能为空");
    }
    this.wxMpService.post(QRCODE_JUMP_DELETE, WxMpGsonBuilder.create().toJson(request));
  }

}
