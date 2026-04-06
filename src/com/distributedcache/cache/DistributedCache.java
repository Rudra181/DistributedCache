package com.distributedcache.cache;

import com.distributedcache.db.DatabaseLoader;
import com.distributedcache.exception.NodeNotFoundException;
import com.distributedcache.model.CacheConfig;
import com.distributedcache.observer.CacheObserver;
import com.distributedcache.observer.InvalidationObserver;
import com.distributedcache.strategy.DistributionStrategy;
import java.util.ArrayList;
import java.util.List;

public class DistributedCache implements Cache {

    private final List<CacheNode> nodes;
    private final DistributionStrategy distributionStrategy;
    private final DatabaseLoader databaseLoader;
    private final CacheConfig config;

    public DistributedCache(CacheConfig config, DistributionStrategy strategy, DatabaseLoader loader) {
        this.config = config;
        this.distributionStrategy = strategy;
        this.databaseLoader = loader;
        this.nodes = new ArrayList<>();
    }

    public void addNode(CacheNode node) {
        for (CacheNode existingNode : nodes) {
            InvalidationObserver observer = new InvalidationObserver(node);
            existingNode.registerObserver(observer);
        }

        for (CacheNode existingNode : nodes) {
            InvalidationObserver observer = new InvalidationObserver(existingNode);
            node.registerObserver(observer);
        }

        nodes.add(node);
        System.out.println("DistributedCache: node " + node.getNodeId() + " added. Total nodes: " + nodes.size() + ".");

        for (CacheNode currentNode : nodes) {
            java.lang.reflect.Field observersField = null;
            try {
                observersField = CacheNode.class.getDeclaredField("observers");
                observersField.setAccessible(true);
                List<CacheObserver> observersList = (List<CacheObserver>) observersField.get(currentNode);
                for (CacheObserver observer : observersList) {
                    observer.onNodeAdded(node.getNodeId());
                }
            } catch (Exception e) {
            }
        }
    }

    public void removeNode(CacheNode node) {
        nodes.remove(node);
        System.out.println("DistributedCache: node " + node.getNodeId() + " removed.");
    }

    public void put(String key, Object value) {
        put(key, value, config.getDefaultTtlSeconds());
    }

    public void put(String key, Object value, int ttlSeconds) {
        if (nodes.isEmpty()) {
            throw new NodeNotFoundException("No nodes in cache.");
        }
        CacheNode node = distributionStrategy.getNodeForKey(key, nodes);
        node.put(key, value, ttlSeconds);
    }

    public Object get(String key) {
        if (nodes.isEmpty()) {
            throw new NodeNotFoundException("No nodes in cache.");
        }
        CacheNode node = distributionStrategy.getNodeForKey(key, nodes);
        Object result = node.get(key);

        if (result == null) {
            System.out.println("DistributedCache: cache miss for key " + key + ", loading from DB.");
            Object loadedValue = databaseLoader.load(key);
            if (loadedValue != null) {
                node.put(key, loadedValue, config.getDefaultTtlSeconds());
            }
            return loadedValue;
        }

        return result;
    }

    public void evict(String key) {
        for (CacheNode node : nodes) {
            node.evict(key);
        }
    }

    public void clear() {
        for (CacheNode node : nodes) {
            node.clear();
        }
    }
}
