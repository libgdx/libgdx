package com.badlogic.gdx.scenes.scene2d.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import org.junit.Test;

public class TreeTest {
	static private class TestNode extends Tree.Node<TestNode, Object, Actor> {
		TestNode (Actor actor) {
			super(actor);
		}
	}

	@Test
	public void debugAllIncludesCollapsedNodeActors () {
		TreeStyle style = new TreeStyle();
		style.plus = new BaseDrawable();
		style.minus = new BaseDrawable();
		Tree<TestNode, Object> tree = new Tree<>(style);

		Actor rootActor = new Actor();
		TestNode root = new TestNode(rootActor);
		Actor childActor = new Actor();
		TestNode child = new TestNode(childActor);
		root.add(child);
		tree.add(root);

		assertFalse(childActor.getDebug());
		tree.debugAll();

		assertTrue(rootActor.getDebug());
		assertTrue(childActor.getDebug());

		tree.setDebug(false, true);
		assertFalse(rootActor.getDebug());
		assertFalse(childActor.getDebug());
	}
}
