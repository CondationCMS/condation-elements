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
import lombok.RequiredArgsConstructor;
import com.condation.elements.cache.api.ICache;
import java.util.function.Function;

/**
 *
 * @author t.marx
 * @param <K>
 * @param <V>
 */
@RequiredArgsConstructor
public class LocalCache<K, V> implements ICache<K, V> {
	
	private final Cache<K,V> wrappedCache;
	private final Function<K, V> loader;

	@Override
	public void put(K key, V value) {
		wrappedCache.put(key, value);
	}

	@Override
	public V get(K key, Function<K, V> elementLoader) {
		if (!contains(key)) {
			var value = elementLoader.apply(key);
			if (value != null) {
				wrappedCache.put(key, value);
			}
		}
		return wrappedCache.getIfPresent(key);
	}
	
	@Override
	public V get(K key) {
		return get(key, loader);
	}

	@Override
	public boolean contains(K key) {
		return wrappedCache.getIfPresent(key) != null;
	}

	@Override
	public void invalidate() {
		wrappedCache.invalidateAll();
	}

	@Override
	public void invalidate(K key) {
		wrappedCache.invalidate(key);
	}
}
