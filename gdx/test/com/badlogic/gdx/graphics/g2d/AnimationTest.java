/*
 * Copyright 2026 See AUTHORS file
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.badlogic.gdx.graphics.g2d;

import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.RandomXS128;

public class AnimationTest {
	@Test
	public void nonLoopingForwardStopsAtLastFrame () {
		for (PlayMode mode : new PlayMode[] {PlayMode.NORMAL, PlayMode.LOOP}) {
			assertFrames(mode, false, "ABCCCCC");
		}
	}

	@Test
	public void nonLoopingReverseStopsAtFirstFrame () {
		for (PlayMode mode : new PlayMode[] {PlayMode.REVERSED, PlayMode.LOOP_REVERSED}) {
			assertFrames(mode, false, "CBAAAAA");
		}
	}

	@Test
	public void loopingKeepsDirection () {
		for (PlayMode mode : new PlayMode[] {PlayMode.NORMAL, PlayMode.LOOP}) {
			assertFrames(mode, true, "ABCABCA");
		}
		for (PlayMode mode : new PlayMode[] {PlayMode.REVERSED, PlayMode.LOOP_REVERSED}) {
			assertFrames(mode, true, "CBACBAC");
		}
	}

	@Test
	public void pingPongKeepsItsSequence () {
		assertFrames(PlayMode.LOOP_PINGPONG, true, "ABCBABC");
		assertFrames(PlayMode.LOOP_PINGPONG, false, "ABCBABC");
	}

	@Test
	public void randomKeepsItsSequence () {
		Random previousRandom = MathUtils.random;
		try {
			MathUtils.random = new RandomXS128(1234);
			Animation<String> reference = animation(PlayMode.LOOP_RANDOM);
			StringBuilder expected = new StringBuilder();
			for (int i = 0; i < 7; i++) {
				expected.append(reference.getKeyFrame(i + 0.25f));
			}
			for (boolean looping : new boolean[] {true, false}) {
				MathUtils.random = new RandomXS128(1234);
				assertFrames(PlayMode.LOOP_RANDOM, looping, expected.toString());
			}
		} finally {
			MathUtils.random = previousRandom;
		}
	}

	@Test
	public void singleFrameKeepsItsMode () {
		for (PlayMode mode : PlayMode.values()) {
			Animation<String> animation = new Animation<String>(1f, "only");
			animation.setPlayMode(mode);
			for (boolean looping : new boolean[] {true, false}) {
				Assert.assertEquals("only", animation.getKeyFrame(100.25f, looping));
				Assert.assertEquals(mode, animation.getPlayMode());
			}
		}
	}

	private void assertFrames (PlayMode mode, boolean looping, String expected) {
		Animation<String> animation = animation(mode);
		StringBuilder actual = new StringBuilder();
		for (int i = 0; i < expected.length(); i++) {
			actual.append(animation.getKeyFrame(i + 0.25f, looping));
			Assert.assertEquals(mode, animation.getPlayMode());
		}
		Assert.assertEquals(mode + ", looping=" + looping, expected, actual.toString());
	}

	private Animation<String> animation (PlayMode mode) {
		Animation<String> animation = new Animation<String>(1f, "A", "B", "C");
		animation.setPlayMode(mode);
		return animation;
	}
}
