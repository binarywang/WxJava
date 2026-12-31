package me.chanjar.weixin.mp.api.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpAiOpenService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.enums.AiLangType;
import me.chanjar.weixin.mp.util.requestexecuter.voice.VoiceUploadRequestExecutor;
import org.apache.commons.lang3.StringUtils;

import java.io.File;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.AiOpen.*;

/**
 * Created by BinaryWang on 2018/6/9.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxMpAiOpenServiceImpl implements WxMpAiOpenService {
    private final WxMpService wxMpService;

    @Override
    public void uploadVoice(String voiceId, AiLangType lang, File voiceFile) throws WxErrorException {
        if (StringUtils.isBlank(voiceId) || voiceFile == null || !voiceFile.isFile()) {
            throw new IllegalArgumentException("voiceId 与有效语音文件不能为空");
        }
        if (lang == null) {
            lang = AiLangType.zh_CN;
        }

        this.wxMpService.execute(VoiceUploadRequestExecutor.create(this.wxMpService.getRequestHttp()),
            String.format(VOICE_UPLOAD_URL.getUrl(this.wxMpService.getWxMpConfigStorage()), "mp3",
              SensitiveRequestUtils.encodeQueryValue(voiceId),
              SensitiveRequestUtils.encodeQueryValue(lang.getCode())),
            voiceFile);
    }

    @Override
    public String queryRecognitionResult(String voiceId, AiLangType lang) throws WxErrorException {
        if (StringUtils.isBlank(voiceId)) {
            throw new IllegalArgumentException("voiceId 不能为空");
        }
        if (lang == null) {
            lang = AiLangType.zh_CN;
        }

        String url = VOICE_QUERY_RESULT_URL.getUrl(this.wxMpService.getWxMpConfigStorage())
            + "?voice_id=" + SensitiveRequestUtils.encodeQueryValue(voiceId)
            + "&lang=" + SensitiveRequestUtils.encodeQueryValue(lang.getCode());
        final String response = this.wxMpService.post(url, "");
        WxError error = WxError.fromJson(response, WxType.MP);
        if (error.getErrorCode() != 0) {
            throw new WxErrorException(error);
        }

        return GsonParser.parse(response).get("result").getAsString();
    }

    @Override
    public String recogniseVoice(String voiceId, AiLangType lang, File voiceFile) throws WxErrorException {
        this.uploadVoice(voiceId, lang, voiceFile);
        return this.queryRecognitionResult(voiceId, lang);
    }

    @Override
    public String translate(AiLangType langFrom, AiLangType langTo, String content) throws WxErrorException {
        if (langFrom == null || langTo == null || StringUtils.isBlank(content)) {
            throw new IllegalArgumentException("源语言、目标语言和待翻译文本不能为空");
        }
        String response = this.wxMpService.post(String.format(TRANSLATE_URL.getUrl(this.wxMpService.getWxMpConfigStorage()),
            SensitiveRequestUtils.encodeQueryValue(langFrom.getCode()),
            SensitiveRequestUtils.encodeQueryValue(langTo.getCode())), content);

        WxError error = WxError.fromJson(response, WxType.MP);
        if (error.getErrorCode() != 0) {
            throw new WxErrorException(error);
        }

        return GsonParser.parse(response).get("to_content").getAsString();
    }
}
