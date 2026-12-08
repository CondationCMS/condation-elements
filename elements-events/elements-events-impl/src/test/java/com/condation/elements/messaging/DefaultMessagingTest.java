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


import com.condation.elements.messaging.api.Messaging;
import com.condation.elements.messaging.api.Topic;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author t.marx
 */
public class DefaultMessagingTest {
	
	Messaging messaging;
	
	@BeforeEach
	void setup () {
		messaging = new DefaultMessaging("test-site");
	}

	@Test
	public void testSomeMethod() {
		
		AtomicBoolean received = new AtomicBoolean(false);
		messaging.topic("test/test").subscribe((data) -> {
			System.out.println(data.value);
			received.set(true);
		}, AnotherObject.class);
		
		messaging.topic("test/test").publish(new DataObject("Hello CondationCMS!"), Topic.Mode.SYNC);
		
		Awaitility.await()
				.atMost(Duration.ofSeconds(1))
				.until(received::get);
	}

    @Test
    void subscriptionCanBeClosedToStopReceivingMessages() {
        AtomicInteger received = new AtomicInteger();
        var topic = messaging.topic("test/cancellable");
        var subscription = topic.subscribeWithHandle(data -> received.incrementAndGet(), String.class);

        topic.publish("first", Topic.Mode.SYNC);
        subscription.close();
        subscription.close();
        topic.publish("second", Topic.Mode.SYNC);

        org.assertj.core.api.Assertions.assertThat(received.get()).isEqualTo(1);
    }
	
	public static record DataObject (String value){}
	public static record AnotherObject (String value){}
}
