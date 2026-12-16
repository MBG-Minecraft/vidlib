package dev.latvian.mods.vidlib.feature.progressqueue;

import dev.latvian.mods.klib.color.ColoredText;
import dev.latvian.mods.vidlib.feature.platform.VLPlatformHelper;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class ProgressQueue {
	public static final ReentrantLock LOCK = new ReentrantLock();
	private static final AtomicInteger BLOCKING_EXIT_COUNT = new AtomicInteger();

	@ApiStatus.Internal
	public static final LinkedList<ProgressQueue> ACTIVE = new LinkedList<>();

	public static ProgressQueue createBlocking(String name) {
		var queue = new ProgressQueue(name);
		queue.bottomText = "Please keep the game open!";
		queue.hideInGame = true;
		return queue;
	}

	public static ProgressItem queueSingleItem(String title) {
		var queue = new ProgressQueue(title);
		return queue.addItem();
	}

	public static ProgressItem queueSingleItem(String title, ProgressItemNameFunction name) {
		var queue = new ProgressQueue(title);
		return queue.addItem("", name);
	}

	public static ProgressItem queueError(String title, String error) {
		var queue = new ProgressQueue(title);
		var item = queue.addItem();
		item.setSize(0L);

		if (!error.isEmpty()) {
			item.error(error);
		}

		queue.display();
		return item;
	}

	public static void beginBlockingExit() {
		BLOCKING_EXIT_COUNT.incrementAndGet();
	}

	public static void endBlockingExit() {
		BLOCKING_EXIT_COUNT.updateAndGet(count -> Math.max(0, count - 1));
	}

	public static boolean isBlockingExit() {
		if (BLOCKING_EXIT_COUNT.get() > 0) {
			return true;
		}

		LOCK.lock();

		try {
			for (var queue : ProgressQueue.ACTIVE) {
				for (var item : queue.items) {
					if (item.isBlockingExit()) {
						return true;
					}
				}
			}

			return false;
		} finally {
			LOCK.unlock();
		}
	}

	public final List<ProgressItem> items;
	public String topText;
	public String bottomText;
	public final List<ColoredText> errors;
	public boolean hideInGame;
	public boolean canCancel;
	boolean open;
	boolean active;

	public ProgressQueue(String topText) {
		this.items = new ArrayList<>(1);
		this.topText = topText;
		this.bottomText = "";
		this.errors = new ArrayList<>(0);
		this.hideInGame = false;
		this.canCancel = false;
		this.open = true;
		this.active = false;
	}

	public ProgressQueue() {
		this("Loading...");
	}

	public ProgressItem addItem(String label, ProgressItemNameFunction nameFunction) {
		var item = new ProgressItem(this, label, nameFunction);

		LOCK.lock();

		try {
			items.add(item);
		} finally {
			LOCK.unlock();
		}

		return item;
	}

	public ProgressItem addItem(String name) {
		return addItem(name, ProgressItemNameFunction.PERCENT);
	}

	public ProgressItem addItem() {
		return addItem("", ProgressItemNameFunction.PERCENT);
	}

	public void clear() {
		LOCK.lock();

		try {
			items.clear();
		} finally {
			LOCK.unlock();
		}
	}

	public void display() {
		LOCK.lock();

		try {
			if (!active) {
				active = true;
				open = true;
				VLPlatformHelper.INSTANCE.displayProgressQueue(this);
			}
		} finally {
			LOCK.unlock();
		}
	}

	public boolean isCancelled() {
		return !open;
	}

	public void error(ColoredText error) {
		LOCK.lock();

		try {
			errors.add(error);
		} finally {
			LOCK.unlock();
		}
	}

	public void error(String error) {
		error(ColoredText.of(error));
	}

	public void warning(String error) {
		error(ColoredText.warning(error));
	}
}
