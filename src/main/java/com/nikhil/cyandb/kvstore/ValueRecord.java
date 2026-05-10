package com.nikhil.cyandb.kvstore;

public record ValueRecord(
    byte[] value,
    long expiresAtMillis
){
    public boolean isExpired(){
        return expiresAtMillis > 0 && System.currentTimeMillis() > expiresAtMillis;
    }

    public static ValueRecord permanent(byte[] value){
        return new ValueRecord(value, 0);
    }

    public ValueRecord withTtl(long ttlMillis){
        return new ValueRecord(this.value, System.currentTimeMillis() + ttlMillis);
    }
}