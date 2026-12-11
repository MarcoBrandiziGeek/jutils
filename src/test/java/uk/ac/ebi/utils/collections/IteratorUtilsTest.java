package uk.ac.ebi.utils.collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.Iterator;
import java.util.NoSuchElementException;

import org.apache.commons.lang3.mutable.MutableInt;
import org.junit.jupiter.api.Test;

/**
 *
 * @author Marco Brandizi
 * <dl><dt>Date:</dt><dd>7 Oct 2024</dd></dl>
 *
 */
public class IteratorUtilsTest
{
	@Test
	public void testSupplier2Iterator ()
	{
		Integer n = 10;
		MutableInt i = new MutableInt ();
		
		Iterator<Integer> itr = IteratorUtils.supplier2Iterator ( () -> {
			int i1 = i.getAndIncrement (); 
			return i1 < n ? i1 : null;
		});
		
		Integer i1 = 0;
		while ( itr.hasNext () )
		{
			assertThat ( itr.next () )
				.as ( "Iterator value #%d", i1 )
				.isEqualTo ( i1++ );
		}
		
		assertThat ( i1 )
			.as ( "End value after the iteration" )
			.isEqualTo ( n );

		assertThatExceptionOfType ( NoSuchElementException.class )
		.as ( "next() raises an exception after the first null from the supplier" )
		.isThrownBy ( itr::next  )
		.withMessageContaining ( "no more elements" );

	}
	
	@Test
	public void testSupplier2IteratorEmptySupplier ()
	{
		Iterator<Integer> itr = IteratorUtils.supplier2Iterator ( () -> null );
		assertThat ( itr )
			.as ( "Iterator over an empty supplier" )
			.isExhausted ();
	}
}
