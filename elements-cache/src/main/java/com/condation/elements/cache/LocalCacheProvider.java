package com.condation.elements.cache;

/*-
 * #%L
 * Elements Cache
 * %%
 * Copyright (C) 2026 CondationElements
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.condation.elements.cache.api.CacheManager;
import com.condation.elements.cache.api.CacheProvider;
import com.condation.elements.cache.api.ICache;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;

/**
 *
 * @author t.marx
 */
public class LocalCacheProvider implements CacheProvider {

	private final ConcurrentMap<String, ICache> caches = new ConcurrentHashMap<>();

	private <K, V> Cache<K, V> buildCache(CacheManager.CacheConfig config) {
		var cache = Caffeine.newBuilder();

		if (config.maxSize() != null) {
			cache.maximumSize(config.maxSize());
		}
		if (config.lifeTime() != null) {
			cache.expireAfterAccess(config.lifeTime());
			cache.expireAfterWrite(config.lifeTime());
		}

		return cache.build();
	}

	@Override
	public <K, V> ICache<K, V> getCache(String name, CacheManager.CacheConfig config) {
		return caches.computeIfAbsent(name, (cacheName)
				-> new LocalCache(
						buildCache(config),
						(key) -> null)
		);
	}

	@Override
	public <K, V> ICache<K, V> getCache(String name, CacheManager.CacheConfig config, Function<K, V> loader) {
		return caches.computeIfAbsent(name, (cacheName)
				-> new LocalCache(
						buildCache(config),
						loader)
		);
	}

    @Override
    public <K, V> Optional<ICache<K, V>> getCache(String name) {
        return Optional.ofNullable(caches.get(name));
    }

}
