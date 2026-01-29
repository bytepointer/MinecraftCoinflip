package com.byterpointer.minecraft.coinflip.utils;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.byterpointer.minecraft.coinflip.structures.CacheData;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

public class CacheManager {

    Cache<UUID, UUID> userCache =
            Caffeine.newBuilder()
                    .expireAfterWrite(60, TimeUnit.SECONDS)
                    .build();

    Cache<UUID, CacheData> coinflipCache =
            Caffeine.newBuilder()
                    .expireAfterWrite(60, TimeUnit.SECONDS)
                    .build();

    public CacheData getCoinflip(UUID key) {

        return coinflipCache.getIfPresent(key);
    }

    public void setCoinflip(UUID key, CacheData value) {

        coinflipCache.put(key, value);
    }

    public boolean removeCoinflip(UUID key) {

        coinflipCache.invalidate(key);
        return true;
    }

    public UUID getUser(UUID key) {

        return userCache.getIfPresent(key);
    }

    public void setUser(UUID key, UUID value) {

        userCache.put(key, value);
    }

    public boolean removeUser(UUID key) {

        coinflipCache.invalidate(key);
        return true;
    }

}
