package com.nikhil.cyandb.kvstore;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

public class ConcurrentKVStore {
    private final Cache<String, ValueRecord> cache;
    
    public ConcurrentKVStore(long maxEntries){
        this.cache = Caffeine.newBuilder().maximumSize(maxEntries).build();
    }


    public void set(String key, byte[] value){
        cache.put(key, ValueRecord.permanent(value));
    }

    public byte[] get(String key){
        ValueRecord record = cache.getIfPresent(key);

        if (record == null){
            return null;
        }

        if (record.isExpired()){
            cache.invalidate(key);
            return null;
        }

        return record.value();
    }

    public void delete(String key){
        cache.invalidate(key);
    }

    public void expire(String key, long ttlMillis){
        ValueRecord record = cache.getIfPresent(key);

        if(record == null) return;
        
        cache.put(key, record.withTtl(ttlMillis));
    }

    public long estimatedSize() {
        return cache.estimatedSize();
    }
}