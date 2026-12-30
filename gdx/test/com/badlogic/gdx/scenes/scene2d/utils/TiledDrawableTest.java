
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
			List<float[]> original = draw(align, false, false);
			assertEquals(align == Align.center ? 9 : 4, original.size());
			for (int flip = 1; flip <= 3; flip++) {
				boolean flipX = (flip & 1) != 0, flipY = (flip & 2) != 0;
				List<float[]> flipped = draw(align, flipX, flipY);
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

	private List<float[]> draw (int align, boolean flipX, boolean flipY) {
		TextureRegion region = new TextureRegion(texture, 4, 4, 16, 16);
		region.flip(flipX, flipY);
		List<float[]> coords = new ArrayList<>();
		Batch batch = (Batch)Proxy.newProxyInstance(Batch.class.getClassLoader(), new Class[] {Batch.class},
			(proxy, method, args) -> {
				coords.add(new float[] {(float)args[5], (float)args[6], (float)args[7], (float)args[8]});
				return null;
			});
		TiledDrawable.draw(batch, region, 0, 0, 40, 48, 2, align);
		return coords;
	}
}
