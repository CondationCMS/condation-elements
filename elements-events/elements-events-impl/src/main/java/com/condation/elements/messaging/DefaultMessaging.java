package com.condation.elements.messaging;

/*-
 * #%L
 * Elements Events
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


import com.condation.elements.messaging.api.Topic;
import com.condation.elements.messaging.api.Messaging;
import com.condation.elements.events.api.Event;
import com.condation.elements.events.api.EventListener;
import com.condation.elements.messaging.converters.PathConverter;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author t.marx
 */
public class DefaultMessaging implements Messaging {

	static final Gson GSON;
	static {
		GSON = new GsonBuilder()
				.registerTypeHierarchyAdapter(Path.class, new PathConverter())
				.enableComplexMapKeySerialization()
				.create();
	}
	
	public final Multimap<Class<? extends Event>, EventListener> listeners;
	
	Map<String, DefaultTopic> topics;
	
	private final String siteId;
	
	public DefaultMessaging (final String siteId) {
		this.siteId = siteId;
		listeners = ArrayListMultimap.create();
		topics = new HashMap<>();
	}

	@Override
	public Topic topic(String name) {
		return topics.computeIfAbsent(name, (topic) -> new DefaultTopic(topic, siteId));
	}
}
