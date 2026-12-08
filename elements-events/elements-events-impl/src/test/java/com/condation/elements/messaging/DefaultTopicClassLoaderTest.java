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


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.net.URLClassLoader;
import com.condation.elements.messaging.api.Listener;
import com.condation.elements.messaging.api.Topic;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;

@Slf4j
class DefaultTopicClassLoaderTest {

    private URLClassLoader loader1;
    private URLClassLoader loader2;
    private DefaultTopic topic;

    @BeforeEach
    void setUp() throws Exception {
        URL[] urls = {};  // Leere URL für einen separaten Classloader-Kontext

        // Zwei separate Classloader instanziieren
        loader1 = new URLClassLoader(urls, getClass().getClassLoader());
        loader2 = new URLClassLoader(urls, getClass().getClassLoader());

        // DefaultTopic-Instanz in loader1 erstellen
        Class<?> topicClass = loader1.loadClass("com.condation.elements.messaging.DefaultTopic");
        Constructor<?> constructor = topicClass.getDeclaredConstructor(String.class, String.class);
        constructor.setAccessible(true);
        topic = (DefaultTopic) constructor.newInstance("TestTopic", "test-site");
    }
	
	@AfterEach
	void teardown () throws IOException {
		loader1.close();
		loader2.close();
	}

    @Test
    void testPublishWithDifferentClassLoaders() throws Exception {
        // Listener im ersten Classloader hinzufügen
        Listener<String> listener1 = createListener(loader1, "Listener1");
        topic.subscribe(listener1, String.class);

        // Listener im zweiten Classloader hinzufügen
        Listener<String> listener2 = createListener(loader2, "Listener2");
        topic.subscribe(listener2, String.class);

        // Nachricht senden
        topic.publish("Test Message", Topic.Mode.SYNC);

        // Überprüfen, ob Listener die Nachricht empfangen haben
        // Dies hängt von einer Implementierung des Listeners ab, die das Empfangen der Nachrichten prüfbar macht
        // Eventuell mit Logging oder Zählvariablen in jedem Listener
    }

    private Listener<String> createListener(URLClassLoader loader, String listenerName) throws Exception {
        Class<?> listenerClass = loader.loadClass("com.condation.elements.messaging.api.Listener");
        return new Listener<String>() {
            @Override
            public void receive(String message) {
                log.info("Message received in " + listenerName + ": " + message);
            }
        };
    }
}
