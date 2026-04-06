# Distributed Cache System

A Java implementation of a distributed caching system with consistent hashing, LRU eviction, TTL-based expiry, and cross-node invalidation via the Observer pattern.

## Architecture

The system implements a **Proxy Pattern** where a central `DistributedCache` orchestrates multiple `CacheNode` instances, routing requests via a `DistributionStrategy` and managing data consistency through observers.

### Core Components

- **Cache (Interface)**: Contract for all cache implementations
- **DistributedCache**: Top-level orchestrator managing nodes and database misses
- **CacheNode**: Individual cache node storing key-value pairs with eviction and TTL
- **CacheEntry**: Value object wrapping cached data with expiry and access tracking
- **CacheConfig**: Configuration holder for cache sizing and TTL defaults

### Strategies

- **DistributionStrategy (Interface)**: Route keys to nodes
  - **ModuloDistributionStrategy**: Consistent hashing via modulo
- **EvictionPolicy (Interface)**: Eviction logic when capacity is exceeded
  - **LRUEvictionPolicy**: Evict least recently used entry

### Observer Pattern

- **CacheObserver (Interface)**: Observer contract for node events
- **InvalidationObserver**: Cross-node invalidation when peers write

## Class Diagram

![Distributed Cache UML Diagram](image5.png)

## Features

- Distributed key-value storage across multiple nodes
- TTL-based automatic expiry
- Least-Recently-Used (LRU) eviction policy
- Cross-node cache invalidation on writes
- Database fallback on cache miss

## Usage

```java
CacheConfig config = new CacheConfig(3, 60);  // max 3 entries/node, 60s TTL
DatabaseLoader db = new DatabaseLoader();
Cache cache = new DistributedCache(config, new ModuloDistributionStrategy(), db);

CacheNode node1 = new CacheNode("node-1", config, new LRUEvictionPolicy());
CacheNode node2 = new CacheNode("node-2", config, new LRUEvictionPolicy());

((DistributedCache) cache).addNode(node1);
((DistributedCache) cache).addNode(node2);

cache.put("user:1", "Alice");
Object value = cache.get("user:1");  // Returns "Alice"
cache.evict("user:1");
```

## Design Patterns Used

- **Proxy Pattern**: DistributedCache proxies requests to appropriate CacheNode
- **Strategy Pattern**: DistributionStrategy and EvictionPolicy are pluggable
- **Observer Pattern**: InvalidationObserver notifies nodes of write operations
- **Value Object**: CacheEntry encapsulates entry metadata

## Package Structure

```
com.distributedcache
├── cache
│   ├── Cache.java (interface)
│   ├── CacheNode.java
│   └── DistributedCache.java
├── model
│   ├── CacheConfig.java
│   └── CacheEntry.java
├── strategy
│   ├── DistributionStrategy.java (interface)
│   ├── ModuloDistributionStrategy.java
│   ├── EvictionPolicy.java (interface)
│   └── LRUEvictionPolicy.java
├── observer
│   ├── CacheObserver.java (interface)
│   └── InvalidationObserver.java
├── db
│   └── DatabaseLoader.java
└── exception
    ├── CacheException.java
    └── NodeNotFoundException.java
```

## Running

```bash
javac -d bin -sourcepath src src/com/distributedcache/**/*.java
java -cp bin com.distributedcache.Main
```
