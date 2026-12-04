package uk.ac.ebi.utils.collections;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Iterator;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

/**
 * @author Marco Brandizi
 * <dl><dt>Date:</dt><dd>7 Oct 2024</dd></dl>
 *
 */
public class PaginationIteratorTest
{
	@Test
	public void testPaginationIterator ()
	{
		int npages = 10;
		int pgSize = 100;
		
		Iterator<Integer> pageItr = IntStream.range ( 0, npages ).iterator ();
		Function<Integer, Iterator<Integer>> pageElemProvider = 
			p -> IntStream.range ( p * pgSize, (p + 1) * pgSize  ).iterator ();
		
		var itr = new PaginationIterator<> ( pageItr, pageElemProvider );
		
		Integer i = 0;
		while ( itr.hasNext () )
		{
			assertThat ( itr.next () )
				.as ( "Pagination iterator value #%d", i )
				.isEqualTo ( i );
			i++;
		}
	
		assertThat ( i )
			.as ( "End value after the iteration" )
			.isEqualTo ( npages * pgSize );
	}
	
	@Test
	public void testPaginationIteratorEmptyPager ()
	{
		Iterator<Integer> pageItr = new Iterator<>() 
		{
			@Override
			public Integer next ()
			{
				throw new UnsupportedOperationException ( "It's an empty iterator" );
			}
			
			@Override
			public boolean hasNext ()
			{
				return false;
			}
		};
		
		Function<Integer, Iterator<Integer>> pageElemProvider = 
			p -> IntStream.range ( p * 100, (p + 1) * 100  ).iterator ();

		var itr = new PaginationIterator<> ( pageItr, pageElemProvider );

		assertThat ( itr )
			.as ( "Iterator with empty pager" )
			.isExhausted ();
	}

	
	@Test
	public void testPaginationIteratorEmptyPage ()
	{
		Iterator<Integer> pageItr = IntStream.range ( 0, 10 ).iterator ();
		
		Iterator<Integer> emptyItr = new Iterator<>() 
		{
			@Override
			public Integer next ()
			{
				throw new UnsupportedOperationException ( "It's an empty iterator" );
			}
			
			@Override
			public boolean hasNext ()
			{
				return false;
			}
		};
		
		Function<Integer, Iterator<Integer>> pageElemProvider = 
			p -> emptyItr;

		var itr = new PaginationIterator<> ( pageItr, pageElemProvider );

		assertThat ( itr )
			.as ( "Iterator with empty page" )
			.isExhausted ();
	}
	
	
	@Test
	public void testOffsetBasedPageIterator ()
	{
		int npages = 10;
		int pgSize = 100;
		
		Function<Long, Integer> pgSelector = ofs -> ofs < npages * pgSize ? ofs.intValue () : null;		
		Function<Integer, Iterator<Integer>> pageElemProvider = 
			ofs -> IntStream.range ( ofs, ofs + pgSize  ).iterator ();
		
		var itr = new PaginationIterator<> ( pgSelector, pgSize, pageElemProvider );
		
		Integer i = 0;
		while ( itr.hasNext () )
		{
			assertThat ( itr.next () )
				.as ( "Pagination iterator value #%d (with page selector)", i )
				.isEqualTo ( i );
			i++;
		}
	
		assertThat ( i )
			.as ( "End value after the iteration (with page selector)" )
			.isEqualTo ( npages * pgSize );
	}
	
	@Test
	public void testOffsetBasedElementsIterator ()
	{
		int npages = 10;
		int pgSize = 100;
		
		IntFunction<String> elemProvider = i -> "element " + i;
		
		Function<Long, Iterator<String>> pageQuery = ofs -> ofs < npages * pgSize
			? IntStream.range ( ofs.intValue (), ofs.intValue () + pgSize )
				.mapToObj ( elemProvider )
				.iterator ()
			: null;
				
		var itr = PaginationIterator.offsetBasedElementsIterator ( pageQuery, pgSize );
		
		Integer i = 0;
		while ( itr.hasNext () )
		{
			assertThat ( itr.next () )
				.as ( "offsetBasedElementsIterator() value #%d", i )
				.isEqualTo ( elemProvider.apply ( i ) );
			i++;
		}
			
		assertThat ( i )
			.as ( "End value after the offsetBasedElementsIterator() iteration" )
			.isEqualTo ( npages * pgSize );
	}
		
}
