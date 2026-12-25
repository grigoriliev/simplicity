package eu.ideya.simplicity.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StreamUtilsTest {
	@Test
	public void rejectsNullIteratorImmediately() {
		assertThrows(NullPointerException.class, () -> StreamUtils.stream(null));
	}

	@Test
	public void startsSequentialAndOrderedWithUnknownSize() {
		Stream<String> stream = StreamUtils.stream(List.of("a", "b").iterator());
		assertFalse(stream.isParallel());

		Spliterator<String> source = stream.spliterator();
		assertTrue(source.hasCharacteristics(Spliterator.ORDERED));
		assertEquals(-1L, source.getExactSizeIfKnown());
	}

	@Test
	public void creationDoesNotProbeOrAdvanceTheIterator() {
		Iterator<String> source = new Iterator<>() {
			@Override
			public boolean hasNext() {
				throw new AssertionError("Unexpected availability check");
			}

			@Override
			public String next() {
				throw new AssertionError("Unexpected element request");
			}
		};

		StreamUtils.stream(source);
	}

	@Test
	public void collectsOnlyRemainingElementsInOrderIncludingNullsAndDuplicates() {
		Iterator<String> source = Arrays.asList("a", "b", null, "b", "c").iterator();
		source.next();

		List<String> result = StreamUtils.stream(source).collect(Collectors.toList());

		assertEquals(Arrays.asList("b", null, "b", "c"), result);
		assertFalse(source.hasNext());
	}

	@Test
	public void emptyIteratorProducesAnEmptyStream() {
		assertEquals(0L, StreamUtils.stream(Collections.emptyIterator()).count());
	}

	@Test
	public void findFirstLeavesTheNextElementAvailable() {
		Iterator<String> source = List.of("a", "b").iterator();

		assertEquals("a", StreamUtils.stream(source).findFirst().orElseThrow());
		assertEquals("b", source.next());
	}

	@Test
	public void traversalPropagatesTheIteratorFailure() {
		IllegalStateException failure = new IllegalStateException("Source failed");
		Iterator<String> source = new Iterator<>() {
			@Override
			public boolean hasNext() {
				return true;
			}

			@Override
			public String next() {
				throw failure;
			}
		};

		Stream<String> stream = StreamUtils.stream(source);
		assertSame(failure, assertThrows(IllegalStateException.class, stream::findFirst));
	}

	@Test
	public void closingTheStreamLeavesTheIteratorOpen() {
		try (CloseableIterator source = new CloseableIterator()) {
			StreamUtils.stream(source).close();
			assertFalse(source.closed);
		}
	}

	private static final class CloseableIterator implements Iterator<String>, AutoCloseable {
		private final Iterator<String> delegate = List.of("a").iterator();
		private boolean closed;

		@Override
		public boolean hasNext() {
			return delegate.hasNext();
		}

		@Override
		public String next() {
			return delegate.next();
		}

		@Override
		public void close() {
			closed = true;
		}
	}
}
