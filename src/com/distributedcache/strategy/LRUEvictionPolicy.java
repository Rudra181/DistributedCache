package com.distributedcache.strategy;

import com.distributedcache.model.CacheEntry;
import java.util.Map;

public class LRUEvictionPolicy implements EvictionPolicy {

    public void onAccess(String key) {
    }

    public void onInsert(String key) {
    }

    public String pickEvictionCandidate(Map<String, CacheEntry> store) {
        if (store.isEmpty()) {
            return null;
        }

        String victimKey = null;
        long oldestAccessTime = Long.MAX_VALUE;

        for (String key : store.keySet()) {
            CacheEntry entry = store.get(key);
            if (entry.getLastAccessedMillis() < oldestAccessTime) {
                oldestAccessTime = entry.getLastAccessedMillis();
                victimKey = key;
            }
        }

        return victimKey;
    }
}
