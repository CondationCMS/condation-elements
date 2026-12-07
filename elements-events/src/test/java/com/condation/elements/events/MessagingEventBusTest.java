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




import com.condation.elements.events.api.EventBus;
import com.condation.elements.events.api.EventListener;
import com.condation.elements.events.GenericEvent;
import com.condation.elements.messaging.DefaultMessaging;
import com.condation.elements.messaging.api.Messaging;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author t.marx
 */
public class MessagingEventBusTest {
	
	EventBus eventBus;
	Messaging messaging;
	
	@BeforeEach
	public void setup () {
		messaging = new DefaultMessaging("test-site");
		eventBus = new MessagingEventBus(messaging);
	}

	@Test
	public void register_event() {
		var genericEvent = new GenericEvent("bla", Map.of("message", "Hello world!"));
		var testListener = new TestListener();
		
		eventBus.register(GenericEvent.class, testListener);
		
		eventBus.publish(genericEvent);
		
		Awaitility.await().atMost(Duration.ofSeconds(2)).until(() -> 
			testListener.counter.get() == 1
		);
	}
	
	public static class TestListener implements EventListener<GenericEvent> {

		AtomicInteger counter = new AtomicInteger(0);
		@Override
		public void consum(GenericEvent event) {
			counter.incrementAndGet();
		}
	}
}
