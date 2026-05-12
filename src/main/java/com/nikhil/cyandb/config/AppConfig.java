package com.nikhil.cyandb.config;

import com.nikhil.cyandb.kvstore.ShardedKVStore;
import com.nikhil.cyandb.server.CommandProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    
    @Bean
    public ShardedKVStore shardedKVStore(CyanDbProperties properties){
        return new ShardedKVStore(properties.getShards(), properties.getCacheMaxEntries());
    }

    @Bean
    public CommandProcessor commandProcessor(ShardedKVStore store){
        return new CommandProcessor(store);
    }
}
