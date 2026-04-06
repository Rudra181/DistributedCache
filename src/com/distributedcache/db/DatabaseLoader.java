package com.distributedcache.db;

import java.util.HashMap;
import java.util.Map;

public class DatabaseLoader {

    private final Map<String, Object> fakeDatabase;

    public DatabaseLoader() {
        this.fakeDatabase = new HashMap<>();
        initializeFakeDatabase();
    }

    private void initializeFakeDatabase() {
        fakeDatabase.put("user:1", "Alice");
        fakeDatabase.put("user:2", "Bob");
        fakeDatabase.put("user:3", "Charlie");
        fakeDatabase.put("product:1", "Laptop");
        fakeDatabase.put("product:2", "Phone");
    }

    public Object load(String key) {
        System.out.println("DB: loading key " + key + " from database.");
        return fakeDatabase.get(key);
    }
}
