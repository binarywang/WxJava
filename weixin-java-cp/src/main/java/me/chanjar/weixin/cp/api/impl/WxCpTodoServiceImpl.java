package me.chanjar.weixin.cp.api.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpTodoService;
import me.chanjar.weixin.cp.bean.todo.WxCpTodo;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Todo.*;

/**
 * 企业微信待办接口实现类.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a> created on  2026-08-11
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpTodoServiceImpl implements WxCpTodoService {
  private final WxCpService cpService;

  @Override
  public WxCpTodo get(String todoId) throws WxErrorException {
    if (StringUtils.isBlank(todoId)) {
      throw new IllegalArgumentException("todoId 不能为空");
    }
    final Map<String, Object> param = new HashMap<>(1);
    param.put("todo_id", todoId);
    final String response = postAndSanitize(TODO_GET, WxCpGsonBuilder.create().toJson(param));
    return WxCpGsonBuilder.create().fromJson(response, WxCpTodo.class);
  }

  @Override
  public void update(String todoId, Integer status, List<WxCpTodo.Attendee> attendees) throws WxErrorException {
    if (StringUtils.isBlank(todoId)) {
      throw new IllegalArgumentException("todoId 不能为空");
    }
    if (status != null && status != 0 && status != 1) {
      throw new IllegalArgumentException("status 必须为 0 或 1");
    }
    if (attendees != null) {
      if (attendees.size() > 20) {
        throw new IllegalArgumentException("attendees 最多支持 20 个参与人");
      }
      for (int i = 0; i < attendees.size(); i++) {
        WxCpTodo.Attendee attendee = attendees.get(i);
        if (attendee == null || StringUtils.isBlank(attendee.getUserid())) {
          throw new IllegalArgumentException("attendees[" + i + "].userid 不能为空");
        }
      }
    }
    final Map<String, Object> param = new HashMap<>(3);
    param.put("todo_id", todoId);
    if (status != null) {
      param.put("status", status);
    }
    if (attendees != null && !attendees.isEmpty()) {
      param.put("attendees", attendees);
    }

    postAndSanitize(TODO_UPDATE, WxCpGsonBuilder.create().toJson(param));
  }

  private String postAndSanitize(String path, String requestBody) throws WxErrorException {
    try {
      return this.cpService.post(this.cpService.getWxCpConfigStorage().getApiUrl(path), requestBody);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
