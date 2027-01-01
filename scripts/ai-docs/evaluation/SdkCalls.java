package example;

import static org.mockito.Mockito.*;

/** 记录 SDK 公开方法抛出的异常，避免把底层请求异常当成脱敏后的业务异常。 */
final class SdkCalls {
  private Throwable failure;

  @SuppressWarnings("unchecked")
  <T> T observe(T service) {
    return mock((Class<T>) service.getClass(), withSettings().spiedInstance(service).defaultAnswer(call -> {
      try {
        return call.callRealMethod();
      } catch (Throwable error) {
        failure = error;
        throw error;
      }
    }));
  }

  Throwable failure() {
    return failure;
  }
}
