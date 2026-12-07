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
import com.condation.elements.messaging.api.Listener;
import com.condation.elements.messaging.api.Subscription;
import com.condation.elements.logging.MdcScope;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.extern.slf4j.Slf4j;

/**
 *
 * @author t.marx
 */
@Slf4j
public final class DefaultTopic implements Topic {

	private final List<ListenerHolder> listeners;

	final String name;
	final String siteId;

	record ListenerHolder<T>(Listener<T> listener, Class<T> dataType) {

	}

	;
	
	public DefaultTopic(String name, String siteId) {
		this.name = name;
		this.siteId = siteId;
		listeners = new CopyOnWriteArrayList<>();
	}

	@Override
	public <T> void subscribe(Listener<T> listener, Class<T> dataType) {
		listeners.add(new ListenerHolder<>(listener, dataType));
	}

	@Override
	public <T> Subscription subscribeWithHandle(
			Listener<T> listener, Class<T> dataType) {
		var holder = new ListenerHolder<>(listener, dataType);
		listeners.add(holder);
		return () -> listeners.remove(holder);
	}

	@Override
	public void publish(final Object data, Mode mode) {

		listeners.forEach((listener) -> {
			if (Mode.SYNC.equals(mode)) {
				sendMessage(data, listener);
			} else {
				Thread.startVirtualThread(() -> {
					MdcScope.forSite(siteId).run(() -> {
						sendMessage(data, listener);
					});
				});
			}
		});
	}

	private void sendMessage(final Object data, ListenerHolder listener) {
		try {
			String dataString = DefaultMessaging.GSON.toJson(data);
			Object payload = DefaultMessaging.GSON.fromJson(dataString, listener.dataType);
			listener.listener.receive(payload);
		} catch (Exception e) {
			log.error(null, e);
		}
	}
}
