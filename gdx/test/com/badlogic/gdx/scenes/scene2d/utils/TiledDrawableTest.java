
package com.badlogic.gdx.scenes.scene2d.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;

public class TiledDrawableTest {
	private final Texture texture = new Texture() {
		public int getWidth () {
			return 24;
		}

		public int getHeight () {
			return 24;
		}
	};

	@Test
	public void partialTilesFollowFlippedRegion () {
		// A 16x16 region surrounded by a four-pixel border. Reflecting it mirrors UVs around 0.5.
		for (int align : new int[] {Align.bottomLeft, Align.topRight, Align.center}) {
			List<float[]> original = draw(40, 48, align, false, false);
			assertEquals(align == Align.center ? 9 : 4, original.size());
			for (int flip = 1; flip <= 3; flip++) {
				boolean flipX = (flip & 1) != 0, flipY = (flip & 2) != 0;
				List<float[]> flipped = draw(40, 48, align, flipX, flipY);
				assertEquals(original.size(), flipped.size());
				for (int i = 0; i < original.size(); i++) {
					float[] uv = original.get(i);
					float[] expected = {flipX ? 1 - uv[0] : uv[0], flipY ? 1 - uv[1] : uv[1], flipX ? 1 - uv[2] : uv[2],
						flipY ? 1 - uv[3] : uv[3]};
					assertArrayEquals(expected, flipped.get(i), 0.000001f);
				}
			}
		}
	}

	@Test
	public void areaSmallerThanOneTile () {
		// At 2x scale a 12x20 draw crops a 6x10 rectangle from the 16x16 region.
		for (int align : new int[] {Align.topLeft, Align.top, Align.topRight, Align.left, Align.center, Align.right,
			Align.bottomLeft, Align.bottom, Align.bottomRight}) {
			int left = Align.isLeft(align) ? 4 : Align.isRight(align) ? 14 : 9;
			int top = Align.isTop(align) ? 4 : Align.isBottom(align) ? 10 : 7;
			for (int flip = 0; flip < 4; flip++) {
				boolean flipX = (flip & 1) != 0, flipY = (flip & 2) != 0;
				List<float[]> coords = draw(12, 20, align, flipX, flipY);
				assertEquals(1, coords.size());
				float u = (flipX ? 24 - left : left) / 24f;
				float v = (flipY ? 24 - top : top) / 24f;
				float u2 = u + (flipX ? -6 : 6) / 24f;
				float v2 = v + (flipY ? -10 : 10) / 24f;
				assertArrayEquals(Align.toString(align) + " flipX=" + flipX + " flipY=" + flipY, new float[] {u, v2, u2, v},
					coords.get(0), 0.000001f);
			}
		}
	}

	private List<float[]> draw (int width, int height, int align, boolean flipX, boolean flipY) {
		TextureRegion region = new TextureRegion(texture, 4, 4, 16, 16);
		region.flip(flipX, flipY);
		List<float[]> coords = new ArrayList<>();
		Batch batch = (Batch)Proxy.newProxyInstance(Batch.class.getClassLoader(), new Class[] {Batch.class},
			(proxy, method, args) -> {
				coords.add(new float[] {(float)args[5], (float)args[6], (float)args[7], (float)args[8]});
				return null;
			});
		TiledDrawable.draw(batch, region, 0, 0, width, height, 2, align);
		return coords;
	}
}
