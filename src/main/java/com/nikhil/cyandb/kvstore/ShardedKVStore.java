package com.nikhil.cyandb.kvstore;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.HashMap;

public class ShardedKVStore {
    
    private final ConcurrentKVStore[] shards;
    private final int shardCount;
    private final ConcurrentHashMap<String, LongAdder> keyAccessCounts = new ConcurrentHashMap<>();


    public ShardedKVStore(int shardCount, long cacheMaxEntries){
        if (shardCount <= 0){
            throw new IllegalArgumentException("shardCount must be positive");
        }

        this.shardCount = shardCount;
        this.shards = new ConcurrentKVStore[shardCount];

        long entriesPerShard = Math.max(1, cacheMaxEntries/shardCount);

        for (int i = 0; i < shardCount; i++){
            shards[i] = new ConcurrentKVStore(entriesPerShard);
        }
    }

    public void set(String key, byte[] value){
        recordAccess(key);
        shardFor(key).set(key,value);
    }

    public byte[] get(String key){
        recordAccess(key);
        return shardFor(key).get(key);
    }

    public void delete(String key){
        recordAccess(key);
        shardFor(key).delete(key);
    }

    public void expire(String key, long ttlMillis){
        recordAccess(key);
        shardFor(key).expire(key, ttlMillis);
    }

    public long estimatedSize(){
        long total = 0;

        for (ConcurrentKVStore shard : shards){
            total += shard.estimatedSize();
        }
        return total;
    }

    private ConcurrentKVStore shardFor(String key){
        int index = shardIndex(key);
        return shards[index];
    }

    private int shardIndex(String key){
        return Math.floorMod(key.hashCode(),shardCount);
    }

    private void recordAccess(String key){
        keyAccessCounts.computeIfAbsent(key, k -> new LongAdder()).increment();;
    }

    public Map<String, Long> hotKeys() {
        Map<String, Long> result = new HashMap<>();

        for (Map.Entry<String, LongAdder> entry : keyAccessCounts.entrySet()){
            result.put(entry.getKey(), entry.getValue().sum());
        }
        return result;
    }
}
