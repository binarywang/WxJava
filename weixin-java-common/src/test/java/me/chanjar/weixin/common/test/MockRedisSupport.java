package me.chanjar.weixin.common.test;

import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.Codec;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.connection.ReturnType;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 内存级 Redis Mock 工具，支持 JedisPool / StringRedisTemplate / RedissonClient 的离线单元测试。
 */
public final class MockRedisSupport {

  private MockRedisSupport() {
  }

  public static JedisPool mockJedisPool() {
    InMemoryRedisStore store = new InMemoryRedisStore();
    JedisPool pool = mock(JedisPool.class);
    Jedis jedis = mock(Jedis.class);

    when(pool.getResource()).thenReturn(jedis);
    when(jedis.get(anyString())).thenAnswer(inv -> store.get(inv.getArgument(0)));
    when(jedis.set(anyString(), anyString())).thenAnswer(inv -> {
      store.set(inv.getArgument(0), inv.getArgument(1), -1L);
      return "OK";
    });
    when(jedis.setex(anyString(), anyInt(), anyString())).thenAnswer(inv -> {
      int sec = inv.getArgument(1);
      store.set(inv.getArgument(0), inv.getArgument(2), sec > 0 ? TimeUnit.SECONDS.toMillis(sec) : -1L);
      return "OK";
    });
    when(jedis.psetex(anyString(), anyLong(), anyString())).thenAnswer(inv -> {
      long ms = inv.getArgument(1);
      store.set(inv.getArgument(0), inv.getArgument(2), ms > 0 ? ms : -1L);
      return "OK";
    });
    when(jedis.ttl(anyString())).thenAnswer(inv -> store.ttlSeconds(inv.getArgument(0)));
    when(jedis.pttl(anyString())).thenAnswer(inv -> store.ttlMillis(inv.getArgument(0)));
    when(jedis.expire(anyString(), anyInt())).thenAnswer(inv ->
      store.expireMillis(inv.getArgument(0), TimeUnit.SECONDS.toMillis((Integer) inv.getArgument(1))) ? 1L : 0L);
    when(jedis.pexpire(anyString(), anyLong())).thenAnswer(inv ->
      store.expireMillis(inv.getArgument(0), inv.getArgument(1)) ? 1L : 0L);
    when(jedis.setnx(anyString(), anyString())).thenAnswer(inv ->
      store.setIfAbsent(inv.getArgument(0), inv.getArgument(1), -1L) ? 1L : 0L);
    when(jedis.exists(anyString())).thenAnswer(inv -> store.exists(inv.getArgument(0)));
    when(jedis.del(anyString())).thenAnswer(inv -> store.delete(inv.getArgument(0)) ? 1L : 0L);
    when(jedis.del(any(String[].class))).thenAnswer(inv -> {
      String[] keys = inv.getArgument(0);
      long count = 0;
      if (keys != null) {
        for (String k : keys) {
          if (store.delete(k)) {
            count++;
          }
        }
      }
      return count;
    });

    return pool;
  }

  public static StringRedisTemplate mockStringRedisTemplate() {
    InMemoryRedisStore store = new InMemoryRedisStore();
    RedisConnectionFactory factory = mock(RedisConnectionFactory.class);
    RedisConnection connection = mock(RedisConnection.class);
    when(factory.getConnection()).thenReturn(connection);
    when(connection.isPipelined()).thenReturn(false);
    when(connection.isQueueing()).thenReturn(false);

    when(connection.get(any(byte[].class))).thenAnswer(inv -> {
      String val = store.get(str(inv.getArgument(0)));
      return val != null ? val.getBytes(StandardCharsets.UTF_8) : null;
    });
    when(connection.set(any(byte[].class), any(byte[].class))).thenAnswer(inv -> {
      store.set(str(inv.getArgument(0)), str(inv.getArgument(1)), -1L);
      return Boolean.TRUE;
    });
    when(connection.set(any(byte[].class), any(byte[].class), any(Expiration.class), any(RedisStringCommands.SetOption.class)))
      .thenAnswer(inv -> {
        String key = str(inv.getArgument(0));
        String val = str(inv.getArgument(1));
        Expiration exp = inv.getArgument(2);
        RedisStringCommands.SetOption opt = inv.getArgument(3);
        long ttlMs = toMillis(exp);
        if (opt == RedisStringCommands.SetOption.SET_IF_ABSENT) {
          return store.setIfAbsent(key, val, ttlMs);
        }
        if (opt == RedisStringCommands.SetOption.SET_IF_PRESENT) {
          return store.setIfPresent(key, val, ttlMs);
        }
        store.set(key, val, ttlMs);
        return Boolean.TRUE;
      });
    when(connection.setEx(any(byte[].class), anyLong(), any(byte[].class))).thenAnswer(inv -> {
      long sec = inv.getArgument(1);
      store.set(str(inv.getArgument(0)), str(inv.getArgument(2)), sec > 0 ? TimeUnit.SECONDS.toMillis(sec) : -1L);
      return Boolean.TRUE;
    });
    when(connection.pSetEx(any(byte[].class), anyLong(), any(byte[].class))).thenAnswer(inv -> {
      long ms = inv.getArgument(1);
      store.set(str(inv.getArgument(0)), str(inv.getArgument(2)), ms > 0 ? ms : -1L);
      return Boolean.TRUE;
    });
    when(connection.setNX(any(byte[].class), any(byte[].class))).thenAnswer(inv ->
      store.setIfAbsent(str(inv.getArgument(0)), str(inv.getArgument(1)), -1L));
    when(connection.ttl(any(byte[].class))).thenAnswer(inv -> store.ttlSeconds(str(inv.getArgument(0))));
    when(connection.ttl(any(byte[].class), any(TimeUnit.class))).thenAnswer(inv -> {
      TimeUnit unit = inv.getArgument(1);
      long ttlMs = store.ttlMillis(str(inv.getArgument(0)));
      if (ttlMs < 0) {
        return ttlMs;
      }
      return unit.convert(ttlMs, TimeUnit.MILLISECONDS);
    });
    when(connection.pTtl(any(byte[].class))).thenAnswer(inv -> store.ttlMillis(str(inv.getArgument(0))));
    when(connection.pTtl(any(byte[].class), any(TimeUnit.class))).thenAnswer(inv -> {
      TimeUnit unit = inv.getArgument(1);
      long ttlMs = store.ttlMillis(str(inv.getArgument(0)));
      if (ttlMs < 0) {
        return ttlMs;
      }
      return unit.convert(ttlMs, TimeUnit.MILLISECONDS);
    });
    when(connection.expire(any(byte[].class), anyLong())).thenAnswer(inv ->
      store.expireMillis(str(inv.getArgument(0)), TimeUnit.SECONDS.toMillis((Long) inv.getArgument(1))));
    when(connection.pExpire(any(byte[].class), anyLong())).thenAnswer(inv ->
      store.expireMillis(str(inv.getArgument(0)), inv.getArgument(1)));
    when(connection.del(any())).thenAnswer(inv -> {
      Object[] args = inv.getArguments();
      long count = 0;
      for (Object arg : args) {
        if (arg instanceof byte[][]) {
          for (byte[] k : (byte[][]) arg) {
            if (store.delete(str(k))) {
              count++;
            }
          }
        } else if (arg instanceof byte[]) {
          if (store.delete(str((byte[]) arg))) {
            count++;
          }
        }
      }
      return count;
    });
    Answer<Object> luaUnlockAnswer = inv -> {
      int numKeys = inv.getArgument(2);
      byte[][] keysAndArgs = extractVarargs(inv.getArguments(), 3);
      if (numKeys >= 1 && keysAndArgs.length >= 2) {
        String key = str(keysAndArgs[0]);
        String expectedVal = str(keysAndArgs[1]);
        return store.compareAndDelete(key, expectedVal) ? 1L : 0L;
      }
      return 0L;
    };
    when(connection.eval(any(byte[].class), any(ReturnType.class), anyInt(), any()))
      .thenAnswer(luaUnlockAnswer);
    when(connection.evalSha(anyString(), any(ReturnType.class), anyInt(), any()))
      .thenAnswer(luaUnlockAnswer);
    when(connection.evalSha(any(byte[].class), any(ReturnType.class), anyInt(), any()))
      .thenAnswer(luaUnlockAnswer);

    StringRedisTemplate template = new StringRedisTemplate(factory);
    template.afterPropertiesSet();
    return template;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  public static RedissonClient mockRedissonClient() {
    InMemoryRedisStore store = new InMemoryRedisStore();
    RedissonClient client = mock(RedissonClient.class);

    when(client.getBucket(anyString())).thenAnswer(inv -> createMockBucket(store, inv.getArgument(0)));
    when(client.getBucket(anyString(), any(Codec.class))).thenAnswer(inv -> createMockBucket(store, inv.getArgument(0)));
    when(client.getLock(anyString())).thenAnswer(inv -> createMockLock(store.getLock(inv.getArgument(0))));
    return client;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static RBucket createMockBucket(InMemoryRedisStore store, String key) {
    RBucket bucket = mock(RBucket.class);
    when(bucket.get()).thenAnswer(inv -> store.get(key));
    doAnswer(inv -> {
      Object val = inv.getArgument(0);
      store.set(key, val != null ? val.toString() : null, -1L);
      return null;
    }).when(bucket).set(any());
    doAnswer(inv -> {
      Object val = inv.getArgument(0);
      long ttl = inv.getArgument(1);
      TimeUnit unit = inv.getArgument(2);
      long ms = ttl > 0 ? unit.toMillis(ttl) : -1L;
      store.set(key, val != null ? val.toString() : null, ms);
      return null;
    }).when(bucket).set(any(), anyLong(), any(TimeUnit.class));
    when(bucket.trySet(any())).thenAnswer(inv -> {
      Object val = inv.getArgument(0);
      return store.setIfAbsent(key, val != null ? val.toString() : null, -1L);
    });
    when(bucket.trySet(any(), anyLong(), any(TimeUnit.class))).thenAnswer(inv -> {
      Object val = inv.getArgument(0);
      long ttl = inv.getArgument(1);
      TimeUnit unit = inv.getArgument(2);
      long ms = ttl > 0 ? unit.toMillis(ttl) : -1L;
      return store.setIfAbsent(key, val != null ? val.toString() : null, ms);
    });
    when(bucket.remainTimeToLive()).thenAnswer(inv -> store.ttlMillis(key));
    when(bucket.expire(anyLong(), any(TimeUnit.class))).thenAnswer(inv -> {
      long ttl = inv.getArgument(0);
      TimeUnit unit = inv.getArgument(1);
      return store.expireMillis(key, unit.toMillis(ttl));
    });
    when(bucket.isExists()).thenAnswer(inv -> store.exists(key));
    when(bucket.delete()).thenAnswer(inv -> store.delete(key));
    return bucket;
  }

  private static RLock createMockLock(ReentrantLock delegate) {
    RLock lock = mock(RLock.class);
    doAnswer(inv -> {
      delegate.lock();
      return null;
    }).when(lock).lock();
    try {
      doAnswer(inv -> {
        delegate.lockInterruptibly();
        return null;
      }).when(lock).lockInterruptibly();
      when(lock.tryLock(anyLong(), any(TimeUnit.class))).thenAnswer(inv ->
        delegate.tryLock(inv.getArgument(0), inv.getArgument(1)));
    } catch (InterruptedException ignored) {
    }
    when(lock.tryLock()).thenAnswer(inv -> delegate.tryLock());
    doAnswer(inv -> {
      if (delegate.isHeldByCurrentThread()) {
        delegate.unlock();
      }
      return null;
    }).when(lock).unlock();
    return lock;
  }

  private static byte[][] extractVarargs(Object[] args, int startIdx) {
    if (args.length == startIdx + 1 && args[startIdx] instanceof byte[][]) {
      return (byte[][]) args[startIdx];
    }
    byte[][] result = new byte[Math.max(0, args.length - startIdx)][];
    for (int i = startIdx; i < args.length; i++) {
      result[i - startIdx] = (byte[]) args[i];
    }
    return result;
  }

  private static long toMillis(Expiration exp) {
    if (exp == null || exp.isPersistent()) {
      return -1L;
    }
    return exp.getExpirationTimeInMilliseconds();
  }

  private static String str(byte[] bytes) {
    return bytes == null ? null : new String(bytes, StandardCharsets.UTF_8);
  }

  private static final class Entry {
    final String value;
    final long expireAtMillis; // -1 means persistent

    Entry(String value, long expireAtMillis) {
      this.value = value;
      this.expireAtMillis = expireAtMillis;
    }

    boolean isExpired(long now) {
      return expireAtMillis > 0 && now >= expireAtMillis;
    }
  }

  private static final class InMemoryRedisStore {
    private final Map<String, Entry> map = new ConcurrentHashMap<>();
    private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    synchronized String get(String key) {
      Entry entry = getActiveEntry(key);
      return entry == null ? null : entry.value;
    }

    synchronized boolean exists(String key) {
      return getActiveEntry(key) != null;
    }

    synchronized void set(String key, String value, long ttlMillis) {
      if (value == null) {
        map.remove(key);
        return;
      }
      long expireAt = ttlMillis > 0 ? System.currentTimeMillis() + ttlMillis : -1L;
      map.put(key, new Entry(value, expireAt));
    }

    synchronized boolean setIfAbsent(String key, String value, long ttlMillis) {
      if (getActiveEntry(key) != null) {
        return false;
      }
      set(key, value, ttlMillis);
      return true;
    }

    synchronized boolean setIfPresent(String key, String value, long ttlMillis) {
      if (getActiveEntry(key) == null) {
        return false;
      }
      set(key, value, ttlMillis);
      return true;
    }

    synchronized long ttlMillis(String key) {
      Entry entry = getActiveEntry(key);
      if (entry == null) {
        return -2L;
      }
      if (entry.expireAtMillis <= 0) {
        return -1L;
      }
      return Math.max(0L, entry.expireAtMillis - System.currentTimeMillis());
    }

    synchronized long ttlSeconds(String key) {
      long ms = ttlMillis(key);
      if (ms < 0) {
        return ms;
      }
      return ms / 1000L;
    }

    synchronized boolean expireMillis(String key, long ttlMillis) {
      Entry entry = getActiveEntry(key);
      if (entry == null) {
        return false;
      }
      if (ttlMillis <= 0) {
        map.remove(key);
      } else {
        map.put(key, new Entry(entry.value, System.currentTimeMillis() + ttlMillis));
      }
      return true;
    }

    synchronized boolean delete(String key) {
      return map.remove(key) != null;
    }

    synchronized boolean compareAndDelete(String key, String expectedValue) {
      Entry entry = getActiveEntry(key);
      if (entry != null && entry.value.equals(expectedValue)) {
        map.remove(key);
        return true;
      }
      return false;
    }

    ReentrantLock getLock(String key) {
      return locks.computeIfAbsent(key, k -> new ReentrantLock());
    }

    private Entry getActiveEntry(String key) {
      Entry entry = map.get(key);
      if (entry == null) {
        return null;
      }
      if (entry.isExpired(System.currentTimeMillis())) {
        map.remove(key);
        return null;
      }
      return entry;
    }
  }
}
