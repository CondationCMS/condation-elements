package com.condation.elements.events;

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


import com.condation.elements.events.api.Event;
import com.condation.elements.events.api.EventBus;
import com.condation.elements.events.api.EventListener;
import com.condation.elements.messaging.api.Messaging;
import com.condation.elements.messaging.api.Topic;
import lombok.extern.slf4j.Slf4j;

/**
 *
 * @author t.marx
 */
@Slf4j
public class MessagingEventBus implements EventBus {

	private final Messaging messaging;

	public MessagingEventBus(final Messaging messaging) {
		this.messaging = messaging;
	}

	@Override
	public <T extends Event> void register(Class<T> eventClass, EventListener<T> listener) {
		messaging.topic(eventClass.getName()).subscribe((data) -> {
			listener.consum(data);
		}, eventClass);
	}

	@Override
	public <T extends Event> void publish(final T event) {
		messaging.topic(event.getClass().getName()).publish(event);
	}

	@Override
	public <T extends Event> void syncPublish(T event) {
		messaging.topic(event.getClass().getName()).publish(event, Topic.Mode.SYNC);
	}
}
