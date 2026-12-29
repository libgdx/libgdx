/*******************************************************************************
 * Copyright 2026 See AUTHORS file.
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

package com.badlogic.gdx.maps.tiled.renderers;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;

public class IsometricTiledMapRendererTest {
	@Test
	public void cullsUsingBothTileDimensions () {
		// Record draw positions without a graphics context.
		List<Float> positions = new ArrayList<>();
		Batch batch = (Batch)Proxy.newProxyInstance(Batch.class.getClassLoader(), new Class<?>[] {Batch.class},
			(proxy, method, args) -> {
				if (method.getName().equals("getColor")) return Color.WHITE;
				if (method.getName().equals("draw")) positions.add(((float[])args[1])[Batch.Y1]);
				return null;
			});
		IsometricTiledMapRenderer renderer = new IsometricTiledMapRenderer(new TiledMap(), 0.5f, batch);

		for (int height : new int[] {128, 192, 256}) {
			TiledMapTileLayer layer = new TiledMapTileLayer(20, 20, 256, height);
			layer.setOffsetY(64);
			TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell().setTile(new StaticTiledMapTile(new TextureRegion()));
			layer.setCell(2, 18, cell);
			layer.setCell(18, 2, cell);

			for (int sign : new int[] {-1, 1}) {
				float y = sign * 4 * height - 32;
				renderer.getViewBounds().set(1280, y, 128, height * 0.5f);
				positions.clear();
				renderer.renderTileLayer(layer);
				assertEquals(1, positions.size());
				assertEquals(y, positions.get(0), 0f);
			}
		}
	}
}
