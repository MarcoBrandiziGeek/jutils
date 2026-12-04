package uk.ac.ebi.utils.runcontrol;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import uk.ac.ebi.utils.runcontrol.StatsExecutorTest.Tester;
import uk.ac.ebi.utils.time.XStopWatch;

/**
 * Test {@link RateLimitedExecutor}.
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>5 Oct 2015</dd></dl>
 *
 */
public class RateLimitedExecutorTest
{
	private Logger log = LogManager.getLogger ( this.getClass () );
	
	@Test
	public void testBasics () 
	{
		Tester tester = new Tester ();
		tester.failRate = -1;
		XStopWatch timer = new XStopWatch ();
		long testTime = 3000;
		double rate = 50;
		RateLimitedExecutor executor = new RateLimitedExecutor ( rate );
		
		for ( timer.start (); timer.getTime () < testTime; )
			executor.execute ( tester );
		
		double actualRate = 1d * tester.calls.get () / ( testTime / 1000d );
		log.info ( "Calls: {}, Actual Rate: {} call/sec", tester.calls.get (), actualRate );
		assertThat ( actualRate )
			.as ( "Actual rate (should be limited)" )
			.isLessThanOrEqualTo ( rate * 1.05 );
	}
	
	@Test
	public void testMultiThreading () throws InterruptedException
	{
		final Tester tester = new Tester ();
		tester.failRate = -1;
		final long testTime = 10 * 1000;
		double rate = 10;
		final RateLimitedExecutor executor = new RateLimitedExecutor ( rate );
		final int nthreads = 5;
		
		Thread[] threads = new Thread [ nthreads ];
		for ( int i = 0; i < nthreads; i++ )
		{
			threads [ i ] = new Thread ( new Runnable() 
			{
				@Override
				public void run ()
				{
					XStopWatch timer = new XStopWatch ();
					for ( timer.start (); timer.getTime () < testTime; ) {
						executor.execute ( tester );
					}
				}
			});
			threads [ i ].start ();
		}
		
		for ( Thread thread: threads ) thread.join ();
		
		double actualRate = 1d * tester.calls.get () / ( testTime / 1000 );
		log.info ( "Calls: {}, Actual Rate: {} call/sec", tester.calls.get (), actualRate );

		// Rather imprecise when running for low time 
		assertThat ( actualRate )
			.as ( "Multi-thread actual rate (should be limited)" )
			.isLessThanOrEqualTo ( rate * 1.30 );
	}
}
