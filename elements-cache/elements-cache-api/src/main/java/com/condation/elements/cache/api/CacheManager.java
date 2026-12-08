package com.condation.elements.cache.api;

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



import java.time.Duration;
import java.util.Optional;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;

/**
 *
 * @author t.marx
 */
@RequiredArgsConstructor
public class CacheManager {
	private final CacheProvider cacheProvider;
	
    public <K, V> Optional<ICache<K, V>> get (String name) {
		return cacheProvider.getCache(name);
	}
    
	public <K, V> ICache<K, V> get (String name, CacheConfig config) {
		return cacheProvider.getCache(name, config);
	}
	
	public <K, V> ICache<K, V> get (String name, CacheConfig config, Function<K, V> loader) {
		return cacheProvider.getCache(name, config, loader);
	}
	
	public record CacheConfig (Long maxSize, Duration lifeTime) {
	}
}
