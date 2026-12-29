
package com.badlogic.gdx.graphics.glutils;

import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;

import org.junit.Assert;
import org.junit.Test;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Gdx2DPixmap;
import com.badlogic.gdx.utils.IntArray;

public class FacedCubemapDataTest {
	@Test
	public void generateMipmapsAfterAllFacesAreUploaded () {
		checkUploads(true);
	}

	@Test
	public void skipMipmapsWhenDisabled () {
		checkUploads(false);
	}

	private void checkUploads (boolean useMipMaps) {
		// Wrap a Java buffer so the test doesn't require the native Pixmap library.
		Pixmap face = new Pixmap(new Gdx2DPixmap(ByteBuffer.allocate(16), new long[] {0, 2, 2, Gdx2DPixmap.GDX2D_FORMAT_RGBA8888}));
		FacedCubemapData data = new FacedCubemapData(face, face, face, face, face, face, useMipMaps);
		IntArray targets = new IntArray();
		GL20 previous = Gdx.gl;
		try {
			Gdx.gl = (GL20)Proxy.newProxyInstance(GL20.class.getClassLoader(), new Class<?>[] {GL20.class},
				(proxy, method, args) -> {
					if (method.getName().equals("glTexImage2D") || method.getName().equals("glGenerateMipmap"))
						targets.add((Integer)args[0]);
					return null;
				});
			data.prepare();
			data.consumeCubemapData();
		} finally {
			Gdx.gl = previous;
		}
		Assert.assertEquals(useMipMaps ? 7 : 6, targets.size);
		for (int i = 0; i < 6; i++)
			Assert.assertEquals(GL20.GL_TEXTURE_CUBE_MAP_POSITIVE_X + i, targets.get(i));
		if (useMipMaps) Assert.assertEquals(GL20.GL_TEXTURE_CUBE_MAP, targets.get(6));
	}
}
