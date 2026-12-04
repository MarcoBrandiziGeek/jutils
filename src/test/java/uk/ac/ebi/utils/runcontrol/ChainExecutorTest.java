package uk.ac.ebi.utils.runcontrol;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.byLessThan;

import java.util.concurrent.Executor;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import uk.ac.ebi.utils.runcontrol.StatsExecutorTest.Tester;
import uk.ac.ebi.utils.time.XStopWatch;

/**
 * Tests {@link ChainExecutor}.
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>6 Oct 2015</dd></dl>
 *
 */
public class ChainExecutorTest
{
	private Logger log = LogManager.getLogger ( this.getClass () );

	@Test
	public void testBasics ()
	{
		Tester tester = new Tester ();
		XStopWatch timer = new XStopWatch ();
		double rate = 50;
		long samplingTime = 500;
		final long testTime = 5000;


		RateLimitedExecutor rateExecutor = new RateLimitedExecutor ( rate );
		StatsExecutor statsExecutor = 
			new StatsExecutor ( this.getClass ().getSimpleName (), samplingTime )
			.setPopUpExceptions ( false ); 
		
		// Calls are first logged by the statistics executor, then considered by the rate limiter.
		// Because of how these two executors are implemented, the whole seq is:
		//   rate-limit step <-- statsExecutor 
		//     action        <-- rateExecutor
		//     stats
		Executor executor = new ChainExecutor ( statsExecutor ).wrap ( rateExecutor );
	
		for ( timer.start (); timer.getTime () < testTime; )
			executor.execute ( tester );
		
		double actualRate = 1d * tester.calls.get () / ( testTime / 1000 );
		log.info ( "Calls: {}, Actual Rate: {} call/sec", tester.calls.get (), actualRate );
		assertThat ( actualRate )
			.as ( "Actual rate (should be limited)" )
			.isLessThanOrEqualTo ( rate * 1.30 );
		
		double failRate = 1d * statsExecutor.getFailedCalls () / statsExecutor.getTotalCalls ();
		log.info ( "Calls: {}, fail rate: {} %", statsExecutor.getTotalCalls (), failRate * 100 );
		assertThat ( statsExecutor.getTotalCalls () )
			.as ( "Total calls" )
			.isPositive ();
		assertThat ( failRate )
			.as ( "Failed calls rate" )
			.isCloseTo ( StatsExecutorTest.FAIL_RATE, byLessThan ( 0.25 ) );
	}
}
