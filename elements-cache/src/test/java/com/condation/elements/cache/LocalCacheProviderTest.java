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


import java.time.Duration;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import com.condation.elements.cache.api.CacheManager;
import com.condation.elements.cache.api.ICache;

/**
 *
 * @author t.marx
 */
public class LocalCacheProviderTest {
	
	CacheManager cachManager = new CacheManager(new LocalCacheProvider());
	
	@Test
	public void cache() {
		ICache<String, String> test1Cache = cachManager.get("test1", 
				new CacheManager.CacheConfig(Long.MAX_VALUE, Duration.ofDays(1)));
		
		test1Cache.put("name", "mr winter");
		Assertions.assertThat(test1Cache.get("name")).isEqualTo("mr winter");
		Assertions.assertThat(test1Cache.contains("name")).isTrue();
	}
	
	@Test
	public void cache_loader() {
		ICache<String, String> test1Cache = cachManager.get("test2", 
				new CacheManager.CacheConfig(Long.MAX_VALUE, Duration.ofDays(1)),
				(key) -> "mr winter");
		
		Assertions.assertThat(test1Cache.get("name")).isEqualTo("mr winter");
		Assertions.assertThat(test1Cache.contains("name")).isTrue();
	}
	
	@Test
	public void test_lifetime() throws InterruptedException {
		ICache<String, String> test1Cache = cachManager.get("test1", 
				new CacheManager.CacheConfig(Long.MAX_VALUE, Duration.ofSeconds(1)));
		
		test1Cache.put("name", "mr winter");
		Assertions.assertThat(test1Cache.get("name")).isEqualTo("mr winter");
		Assertions.assertThat(test1Cache.contains("name")).isTrue();
		Thread.sleep(2000);
		Assertions.assertThat(test1Cache.contains("name")).isFalse();
	}
}
