package uk.ac.ebi.utils.collections;

import static java.lang.System.out;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

/// Tests for [AlphaNumComparator].
public class AlphaNumComparatorTest
{
	@Test
	public void testBasics ()
	{
		String[] alphaNumStrings = new String[] { "Item 2", "Item 1", "Foo", "Foo 10", "Foo 1", "Item 3", "Ultra-Foo" };
		Arrays.sort ( alphaNumStrings, new AlphaNumComparator<String> () );
		
		out.println ( "Sorting Result: " + Arrays.toString ( alphaNumStrings ) );
		
		String expected[] = new String[] { "Foo", "Foo 1", "Foo 10", "Item 1", "Item 2", "Item 3", "Ultra-Foo" };
		assertThat ( alphaNumStrings )
			.as ( "Sorted strings" )
			.containsExactly ( expected );
	}

	@Test
	public void testZeroPadding ()
	{
		String[] alphaNumStrings = new String[] { "Item 02", "Item 01", "Item 3", "Abc", null, "Item 100" };
		Arrays.sort ( alphaNumStrings, new AlphaNumComparator<String> () );
		
		out.println ( "Sorting Result: " + Arrays.toString ( alphaNumStrings ) );

		String expected[] = new String[] { null, "Abc", "Item 3", "Item 01", "Item 02", "Item 100" };
		assertThat ( alphaNumStrings )
			.as ( "Sorted zero-padded strings" )
			.containsExactly ( expected );
	}

}
