/*******************************************************************************
 * Copyright 2011 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/

package com.badlogic.gdx.scenes.scene2d;

import static org.junit.Assert.*;

import org.junit.Test;

/** Tests listener removal when event dispatch fails. */
public class ActorTest {

	@Test
	public void removeListenerAfterException () {
		Actor actor = new Actor();
		RuntimeException failure = new RuntimeException();
		EventListener listener = event -> {
			throw failure;
		};
		actor.addListener(listener);

		assertSame(failure, assertThrows(RuntimeException.class, () -> actor.fire(new Event())).getCause());
		assertTrue(actor.removeListener(listener));
		actor.fire(new Event());
	}

	@Test
	public void captureListenerRemovesItselfBeforeThrowing () {
		Actor actor = new Actor();
		RuntimeException failure = new RuntimeException();
		actor.addCaptureListener(new EventListener() {
			public boolean handle (Event event) {
				actor.removeCaptureListener(this);
				throw failure;
			}
		});

		assertSame(failure, assertThrows(RuntimeException.class, () -> actor.fire(new Event())).getCause());
		actor.fire(new Event());
	}
}
