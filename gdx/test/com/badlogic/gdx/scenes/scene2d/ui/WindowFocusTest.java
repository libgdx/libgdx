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

package com.badlogic.gdx.scenes.scene2d.ui;

import static org.junit.Assert.*;

import java.lang.reflect.Proxy;

import org.junit.Test;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Window.WindowStyle;
import com.badlogic.gdx.scenes.scene2d.utils.FocusListener;
import com.badlogic.gdx.utils.viewport.Viewport;

/** Verifies focus changes when a modal window is hidden. */
public class WindowFocusTest {
	@Test
	public void hidingModalWindowReleasesItsFocus () {
		Files previousFiles = Gdx.files;
		Graphics previousGraphics = Gdx.graphics;
		Gdx.files = stub(Files.class);
		Gdx.graphics = stub(Graphics.class);

		Stage stage = null;
		try {
			stage = new Stage(new Viewport() {
				@Override
				public void update (int screenWidth, int screenHeight, boolean centerCamera) {
				}
			}, stub(Batch.class));
			BitmapFont font = new BitmapFont(new BitmapFontData(), new TextureRegion(), false);
			Window window = new Window("", new WindowStyle(font, Color.WHITE, null));
			Group group = new Group();
			Actor child = new Actor();
			group.addActor(child);
			window.addActor(group);
			Actor other = new Actor();
			stage.addActor(other);
			stage.addActor(window);
			window.setModal(true);
			window.addListener(new FocusListener() {
				@Override
				public void keyboardFocusChanged (FocusEvent event, Actor actor, boolean focused) {
					if (!focused) window.setVisible(false);
				}
			});
			stage.setKeyboardFocus(child);
			stage.setScrollFocus(child);
			assertTrue(stage.keyDown(Keys.SPACE));

			int[] cancelled = new int[3];
			InputListener pointerListener = new InputListener() {
				@Override
				public void touchUp (InputEvent event, float x, float y, int pointer, int button) {
					if (event.isTouchFocusCancel()) cancelled[pointer]++;
				}
			};
			stage.addTouchFocus(pointerListener, window, window, 0, Buttons.LEFT);
			stage.addTouchFocus(pointerListener, child, child, 1, Buttons.LEFT);
			stage.addTouchFocus(pointerListener, other, other, 2, Buttons.LEFT);
			stage.cancelTouchFocus(window);
			assertArrayEquals(new int[] {1, 0, 0}, cancelled);

			window.setVisible(false);
			assertNull(stage.getKeyboardFocus());
			assertNull(stage.getScrollFocus());
			assertFalse(stage.keyDown(Keys.SPACE));
			assertArrayEquals(new int[] {1, 1, 0}, cancelled);
			stage.cancelTouchFocus(other);
			assertArrayEquals(new int[] {1, 1, 1}, cancelled);

			stage.addTouchFocus(event -> {
				event.getStage().removeTouchFocus(pointerListener, child, child, 1, Buttons.LEFT);
				return false;
			}, window, window, 0, Buttons.LEFT);
			stage.addTouchFocus(pointerListener, child, child, 1, Buttons.LEFT);
			stage.addTouchFocus(pointerListener, child, child, 2, Buttons.LEFT);
			stage.unfocus(window);
			assertArrayEquals(new int[] {1, 1, 2}, cancelled);

			stage.setKeyboardFocus(other);
			stage.setScrollFocus(other);
			window.setVisible(true);
			window.setVisible(false);
			assertSame(other, stage.getKeyboardFocus());
			assertSame(other, stage.getScrollFocus());

			window.setModal(false);
			window.setVisible(true);
			stage.setKeyboardFocus(child);
			stage.setScrollFocus(child);
			window.setVisible(false);
			assertSame(child, stage.getKeyboardFocus());
			assertSame(child, stage.getScrollFocus());
		} finally {
			if (stage != null) stage.dispose();
			Gdx.graphics = previousGraphics;
			Gdx.files = previousFiles;
		}
	}

	private static <T> T stub (Class<T> type) {
		return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (proxy, method, args) -> {
			return method.getReturnType() == int.class ? 0 : null;
		}));
	}
}
