package uk.ac.ebi.utils.streams;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.withinPercentage;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

/**
 * Tests for {@link StreamUtils}.
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>25 Jul 2017</dd></dl>
 *
 */
public class StreamUtilsTest
{
	private Logger log = LogManager.getLogger ( this.getClass () );
	
	/**
	 * Base test
	 */
	@Test
	@SuppressWarnings ( "unchecked" )
	public void testTupleStream ()
	{
		Stream<String>[] streams = new Stream[] {
			Stream.of ( "A", "B", "C" ),
			Stream.of ( "X", "Y", "Z" ),
			Stream.of ( "0", "1", "2" )
		};
		
		String[][] expResults = new String [][] {
			new String [] { "A", "X", "0" },
			new String [] { "B", "Y", "1" },
			new String [] { "C", "Z", "2" }
		};
		
		verifyStreamOfStringArrays ( 
			StreamUtils.tupleStream ( streams ),
			expResults
		);
	}
	
	/**
	 * Tests base streams of uneven sizes
	 */
	@Test
	@SuppressWarnings ( "unchecked" )
	public void testTupleStreamUneven ()
	{
		Stream<String>[] streams = new Stream[] {
			Stream.of ( "A", "B", "C" ),
			Stream.of ( "X", "Y" ),
			Stream.of ( "0", "1", "2" )
		};
		
		String[][] expResults = new String [][] {
			new String [] { "A", "X", "0" },
			new String [] { "B", "Y", "1" }
		};
		
		verifyStreamOfStringArrays ( 
			StreamUtils.tupleStream ( streams ),
			expResults
		);
	}

	/**
	 * Tests parallel result
	 */
	@Test
	@SuppressWarnings ( "unchecked" )
	public void testTupleStreamParallel ()
	{		
		Stream<String>[] streams = new Stream[] {
			Stream.of ( "A", "B", "C", "D", "E", "F" ).parallel (),
			Stream.of ( "Q", "W", "E", "R", "T", "Y" ).parallel (),
			Stream.of ( "0", "1", "2", "3", "4", "5" ).parallel ()
		};
		
		String[][] expResults = new String [][] {
			new String [] { "A", "Q", "0" },
			new String [] { "B", "W", "1" },
			new String [] { "C", "E", "2" },
			new String [] { "D", "R", "3" },
			new String [] { "E", "T", "4" },
			new String [] { "F", "Y", "5" }
		};
		
		verifyStreamOfStringArrays ( 
			StreamUtils.tupleStream ( true, streams ),
			expResults
		);
	}

	
	/**
	 * Tests parallel result with uneven inputs.
	 * 
	 * This cannot work, because the split of arrays happen at the cut points and the tuple spliterator cannot 
	 * split correctly from uneven underlining splittings.
	 * 
	 */
	@Test
	@SuppressWarnings ( "unchecked" )
	public void testTupleStreamParallelUnven ()
	{		
		Stream<String>[] streams = new Stream[] {
			Stream.of ( "A", "B", "C", "D", "E", "F" ).parallel (),
			Stream.of ( "Q", "W", "E", "R" ).parallel (),
			Stream.of ( "0", "1", "2", "3", "4", "5" ).parallel ()
		};
		
		String[][] expResults = new String [][] {
			new String [] { "A", "Q", "0" },
			new String [] { "B", "W", "1" },
			new String [] { "C", "E", "2" },
			new String [] { "D", "R", "3" }
		};
		
		assertThatExceptionOfType ( AssertionError.class )
			.as ( "Verification of uneven parallel tuples (expected to fail)" )
			.isThrownBy ( () -> verifyStreamOfStringArrays ( 
				StreamUtils.tupleStream ( true, streams ),
				expResults
			));
	}
	
	
	private void verifyStreamOfStringArrays ( Stream<String[]> input, String[][] expectedResults )
	{
		Object[] results = input
			.collect ( Collectors.toList () )
			.toArray ();
		
		log.info ( "Results:\n{}\n", Arrays.deepToString ( results ) );
		assertThat ( results )
			.as ( "Resulting tuples" )
			.containsExactly ( (Object[]) expectedResults );
	}
	
	@Test
	public void testSampleStream ()
	{
		var testSize = 10000;
		var testSampleSize = 1000;
		var testStrm = IntStream.range ( 0, testSize ).parallel ().mapToObj ( Integer::valueOf );
		
		testStrm = StreamUtils.sampleStream ( testStrm, testSampleSize, testSize );
		
		var actualSize = testStrm.map ( i -> {
			assertThat ( i )
				.as ( "Sample stream value" )
				.isGreaterThanOrEqualTo ( 0 )
				.isLessThan ( testSize );
			return i;
		})
		.parallel ()
		.count ();
				
		assertThat ( actualSize )
			.as ( "Sample size" )
			.isCloseTo ( (long) testSampleSize, withinPercentage ( 20 ) );
	}
}
