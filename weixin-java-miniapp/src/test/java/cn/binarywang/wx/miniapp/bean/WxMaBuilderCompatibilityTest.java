package cn.binarywang.wx.miniapp.bean;

import cn.binarywang.wx.miniapp.bean.scheme.WxMaGenerateNfcSchemeRequest;
import cn.binarywang.wx.miniapp.bean.scheme.WxMaGenerateSchemeRequest;
import cn.binarywang.wx.miniapp.bean.urllink.GenerateUrlLinkRequest;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class WxMaBuilderCompatibilityTest {
  @Test
  public void optionalEnvironmentRemainsUnsetInBuilders() {
    assertThat(WxMaGenerateSchemeRequest.JumpWxa.newBuilder().build().getEnvVersion()).isNull();
    assertThat(WxMaGenerateNfcSchemeRequest.JumpWxa.newBuilder().build().getEnvVersion()).isNull();
    assertThat(GenerateUrlLinkRequest.builder().build().getEnvVersion()).isNull();
    assertThat(new GenerateUrlLinkRequest().getEnvVersion()).isEqualTo("release");
    assertThat(GenerateUrlLinkRequest.builder().envVersion("trial").build().getEnvVersion()).isEqualTo("trial");
  }

  @Test
  public void codePreservesSizingAndColorDefaults() {
    WxaCode code = new WxaCode();
    WxaCode built = WxaCode.builder().build();
    assertThat(code.getEnvVersion()).isEqualTo("release");
    assertThat(built.toJson()).doesNotContain("env_version");
    assertThat(code.getWidth()).isEqualTo(430);
    assertThat(code.isAutoColor()).isTrue();
    assertThat(code.getLineColor()).isEqualTo(new WxMaCodeLineColor("0", "0", "0"));
    assertThat(built.getLineColor()).isNotSameAs(code.getLineColor());
    code.setEnvVersion(null);
    assertThat(built).isEqualTo(code);
  }

  @Test
  public void subscriptionDefaultsRemainSpecificToNoArgConstructor() {
    WxMaSubscribeMessage message = new WxMaSubscribeMessage();
    assertThat(message.getMiniprogramState()).isEqualTo("formal");
    assertThat(message.getLang()).isEqualTo("zh_CN");
    assertThat(WxMaSubscribeMessage.builder().build().toJson()).doesNotContain("miniprogram_state", "lang");
  }
}
